package shop.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import shop.dao.AdminDAO;
import shop.dao.BoardDAO;
import shop.dao.ConfigDAO;
import shop.dao.DB;
import shop.dao.MemberDAO;
import shop.dao.OrderDAO;
import shop.model.Member;
import shop.model.Review;

/* 관리자 — 대시보드 · 매출 분석 · 주문 배송 · 회원 · 공지 · 문의 답변 · 리뷰 */
@WebServlet({ "/admin/dashboard", "/admin/sales", "/admin/product-sales", "/admin/orders", "/admin/members", "/admin/notices", "/admin/qna", "/admin/reviews" })
public class AdminServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void get(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException, SQLException {
		String keyword = param(request, "keyword");
		int page = intParam(request, "page", 1);
		String path = request.getServletPath();
		request.setAttribute("pageUrl", path + "?");
		switch (path) {
		case "/admin/orders":
			request.setAttribute("pageData", OrderDAO.adminPage(keyword, param(request, "deliveryStatus"),
					param(request, "orderStatus"), page));
			request.setAttribute("flow", OrderDAO.FLOW);
			int orderId = intParam(request, "orderId", 0);
			if (orderId > 0) {
				request.setAttribute("detail", OrderDAO.detail(orderId, 0));
			}
			render(request, response, "admin/orders", "주문 · 배송 관리");
			break;
		case "/admin/members":
			request.setAttribute("pageData", MemberDAO.page(keyword, param(request, "role"), page, 10));
			render(request, response, "admin/members", "회원 관리");
			break;
		case "/admin/notices":
			request.setAttribute("pageData", BoardDAO.notices(keyword, page));
			int editId = intParam(request, "editId", 0);
			if (editId > 0) {
				request.setAttribute("editNotice", BoardDAO.notice(editId));
			}
			render(request, response, "admin/notices", "공지 관리");
			break;
		case "/admin/qna":
			boolean onlyWaiting = !"all".equals(param(request, "filter"));
			request.setAttribute("onlyUnanswered", onlyWaiting);
			request.setAttribute("pageData", BoardDAO.adminQna(keyword, onlyWaiting, page));
			request.setAttribute("pageUrl", "/admin/qna?filter=" + (onlyWaiting ? "wait" : "all") + "&");
			render(request, response, "admin/qna", "문의 답변");
			break;
		case "/admin/reviews":
			request.setAttribute("pageData", BoardDAO.adminReviews(keyword, page));
			render(request, response, "admin/reviews", "리뷰 관리");
			break;
		case "/admin/sales":
			salesPage(request);
			render(request, response, "admin/sales", "매출 분석");
			break;
		case "/admin/product-sales":
			salesPage(request);
			productSalesPage(request);
			render(request, response, "admin/product_sales", "상품별 매출");
			break;
		default:
			request.setAttribute("summary", AdminDAO.summary());
			request.setAttribute("salesDaily", AdminDAO.salesDaily(7));
			request.setAttribute("deliveryCounts", AdminDAO.deliveryCounts());
			request.setAttribute("lowStock", AdminDAO.lowStock());
			request.setAttribute("lowStockThreshold", ConfigDAO.number("LOW_STOCK_THRESHOLD", 30));
			render(request, response, "admin/dashboard", "관리자 대시보드");
		}
	}

	/*
	  매출 분석 — 고른 기간의 일별 매출 · 합계와, 바로 앞 같은 길이 기간의 합계 (DB 는 읽기만 한다).
	  range: 7 · 30(기본) · 90 · month(이번 달) · lastmonth(지난 달) · all(첫 매출일부터) · custom(from ~ to, 최대 1년)
	*/
	private void salesPage(HttpServletRequest request) throws SQLException {
		LocalDate today = LocalDate.now();
		String range = param(request, "range", "30");
		LocalDate from;
		LocalDate to = today;
		switch (range) {
		case "7":
			from = today.minusDays(6);
			break;
		case "90":
			from = today.minusDays(89);
			break;
		case "month":
			from = today.withDayOfMonth(1);
			break;
		case "lastmonth":
			from = today.minusMonths(1).withDayOfMonth(1);
			to = from.plusMonths(1).minusDays(1);
			break;
		case "all":
			LocalDate first = AdminDAO.firstSalesDate();
			from = first == null || first.isAfter(today) ? today : first;
			break;
		case "custom":
			from = toDate(param(request, "from"), today.minusDays(29));
			to = toDate(param(request, "to"), today);
			if (from.isAfter(to)) {
				LocalDate swap = from;
				from = to;
				to = swap;
			}
			if (ChronoUnit.DAYS.between(from, to) > 365) {
				from = to.minusDays(365);
			}
			break;
		default:
			range = "30";
			from = today.minusDays(29);
		}
		long days = ChronoUnit.DAYS.between(from, to) + 1;
		List<Map<String, Object>> daily = AdminDAO.salesBetween(from, to);
		Map<String, Object> total = salesTotal(daily);
		Map<String, Object> prev = salesTotal(AdminDAO.salesBetween(from.minusDays(days), from.minusDays(1)));
		long now = (Long) total.get("totalAmount");
		long before = (Long) prev.get("totalAmount");
		request.setAttribute("range", range);
		request.setAttribute("from", from.toString());
		request.setAttribute("to", to.toString());
		request.setAttribute("days", days);
		request.setAttribute("daily", daily);
		request.setAttribute("total", total);
		request.setAttribute("prev", prev);
		request.setAttribute("changeRate", before > 0 ? Math.round((now - before) * 1000.0 / before) / 10.0 : null);
	}

	/*
	  상품별 매출 — salesPage 가 정한 기간(from ~ to)의 상품별 판매와 재고.
	  행마다 매출 비중(%)과 재고 소진 예상 일수(재고 ÷ 기간 하루 평균 판매 포 수)를 붙이고, 위 지표 카드용 합계를 만든다.
	*/
	private void productSalesPage(HttpServletRequest request) throws SQLException {
		String sort = param(request, "sort", "amount");
		sort = "quantity".equals(sort) || "stock".equals(sort) ? sort : "amount";
		int threshold = ConfigDAO.number("LOW_STOCK_THRESHOLD", 30);
		long days = (Long) request.getAttribute("days");
		List<Map<String, Object>> rows = AdminDAO.productSales(LocalDate.parse((String) request.getAttribute("from")),
				LocalDate.parse((String) request.getAttribute("to")), sort);
		long amount = 0, quantity = 0, sold = 0, soldout = 0, low = 0;
		for (Map<String, Object> row : rows) {
			long a = ((Number) row.get("amount")).longValue();
			long q = ((Number) row.get("quantity")).longValue();
			long stock = ((Number) row.get("stock")).longValue();
			amount += a;
			quantity += q;
			sold += q > 0 ? 1 : 0;
			soldout += stock == 0 ? 1 : 0;
			low += stock > 0 && stock <= threshold ? 1 : 0;
			row.put("daysLeft", q > 0 ? (Long) (stock * days / q) : null);
		}
		for (Map<String, Object> row : rows) {
			long a = ((Number) row.get("amount")).longValue();
			row.put("share", amount > 0 ? Math.round(a * 1000.0 / amount) / 10.0 : 0.0);
		}
		Map<String, Object> sum = new LinkedHashMap<String, Object>();
		sum.put("amount", amount);
		sum.put("quantity", quantity);
		sum.put("sold", sold);
		sum.put("unsold", rows.size() - sold);
		sum.put("soldout", soldout);
		sum.put("low", low);
		request.setAttribute("sort", sort);
		request.setAttribute("products", rows);
		request.setAttribute("productTotal", sum);
		request.setAttribute("lowStockThreshold", threshold);
	}

	/* 일별 매출 행을 더한 합계 — 주문 수 · 상품금액 · 배송비 · 합계 · 주문 있는 날 수 · 평균 주문 금액 */
	private static Map<String, Object> salesTotal(List<Map<String, Object>> rows) {
		long orders = 0, goods = 0, delivery = 0, total = 0, activeDays = 0;
		for (Map<String, Object> row : rows) {
			long count = ((Number) row.get("orderCount")).longValue();
			orders += count;
			goods += ((Number) row.get("goodsAmount")).longValue();
			delivery += ((Number) row.get("deliveryAmount")).longValue();
			total += ((Number) row.get("totalAmount")).longValue();
			activeDays += count > 0 ? 1 : 0;
		}
		Map<String, Object> sum = new LinkedHashMap<String, Object>();
		sum.put("orderCount", orders);
		sum.put("goodsAmount", goods);
		sum.put("deliveryAmount", delivery);
		sum.put("totalAmount", total);
		sum.put("activeDays", activeDays);
		sum.put("avgOrder", orders > 0 ? total / orders : 0L);
		return sum;
	}

	/* "yyyy-MM-dd" → 날짜 (비었거나 형식이 틀리면 기본값) */
	private static LocalDate toDate(String value, LocalDate defaultValue) {
		try {
			return LocalDate.parse(value);
		} catch (RuntimeException e) {
			return defaultValue;
		}
	}

	@Override
	protected void post(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException, SQLException {
		int adminId = loginId(request);
		String path = request.getServletPath();
		String go = path;
		try {
			switch (path) {
			case "/admin/orders":
				go = path + returnQuery(request);
				if ("cancel".equals(param(request, "mode"))) {
					OrderServlet.cancel(intParam(request, "orderId", 0), adminId, true);
					flash(request, "주문을 취소했습니다. 재고가 복구되었습니다.");
				} else {
					nextStep(adminId, intParam(request, "deliveryId", 0), param(request, "courier"), param(request, "trackingNo"));
					flash(request, "배송 상태를 다음 단계로 넘겼습니다.");
				}
				break;
			case "/admin/members":
				leaveMember(adminId, intParam(request, "memberId", 0));
				flash(request, "탈퇴 처리했습니다.");
				break;
			case "/admin/notices":
				notice(request, adminId);
				break;
			case "/admin/qna":
				answerQna(request, adminId);
				break;
			case "/admin/reviews":
				deleteReview(request, adminId);
				break;
			}
		} catch (Fail e) {
			flashError(request, e.getMessage());
		}
		redirect(request, response, go);
	}

	/* 목록 화면의 검색 조건을 유지해서 돌아간다 (열려 있던 주문 상세 orderId 는 뺀다) */
	private String returnQuery(HttpServletRequest request) {
		String query = request.getParameter("returnQuery");
		if (query == null || query.contains("\r") || query.contains("\n")) {
			return "";
		}
		StringBuilder kept = new StringBuilder();
		for (String pair : query.split("&")) {
			if (!pair.isEmpty() && !pair.startsWith("orderId=")) {
				kept.append(kept.length() == 0 ? "?" : "&").append(pair);
			}
		}
		return kept.toString();
	}

	/* 배송 다음 단계로 — 배송중으로 넘길 때는 택배사 · 운송장 번호가 필요하다 */
	private void nextStep(int adminId, int deliveryId, String courier, String trackingNo) throws SQLException {
		String from = OrderDAO.deliveryStatus(deliveryId);
		if (from == null) {
			throw new Fail("배송 정보를 찾을 수 없습니다.");
		}
		int step = OrderDAO.step(from);
		if (step < 0 || step == OrderDAO.FLOW.length - 1) {
			throw new Fail("이미 배송완료된 주문입니다.");
		}
		String to = OrderDAO.FLOW[step + 1];
		boolean shipping = "배송중".equals(to);
		if (shipping && (isEmpty(courier) || isEmpty(trackingNo))) {
			throw new Fail("택배사와 운송장 번호를 입력해야 배송중으로 넘어갑니다.");
		}
		DB.begin();
		try {
			if (OrderDAO.moveNext(deliveryId, from, to, courier, trackingNo) == 0) {
				throw new Fail("배송 상태가 이미 바뀌었습니다. 새로고침 후 다시 시도하세요.");
			}
			OrderDAO.addHistory(deliveryId, from, to, adminId);
			AdminDAO.adminLog(adminId, "DELIVERY_NEXT_STEP", "delivery", deliveryId, from + " -> " + to);
			if (shipping) {
				AdminDAO.adminLog(adminId, "DELIVERY_TRACKING_SET", "delivery", deliveryId, courier + " / " + trackingNo);
			}
			DB.commit();
		} finally {
			DB.end();
		}
	}

	private void leaveMember(int adminId, int memberId) throws SQLException {
		Member target = MemberDAO.byId(memberId);
		if (target == null) {
			throw new Fail("회원을 찾을 수 없습니다.");
		}
		if (!"USER".equals(target.getRole())) {
			throw new Fail("일반 회원만 탈퇴 처리할 수 있습니다.");
		}
		if ("LEFT".equals(target.getStatus())) {
			throw new Fail("이미 탈퇴한 회원입니다.");
		}
		DB.begin();
		try {
			if (MemberDAO.leave(memberId, true) == 0) {
				throw new Fail("탈퇴 처리하지 못했습니다.");
			}
			AdminDAO.adminLog(adminId, "MEMBER_LEAVE", "member", memberId, target.getLoginId() + ": ACTIVE -> LEFT");
			DB.commit();
		} finally {
			DB.end();
		}
	}

	private void notice(HttpServletRequest request, int adminId) throws SQLException {
		int noticeId = intParam(request, "noticeId", 0);
		String title = param(request, "title");
		String content = param(request, "content");
		if ("delete".equals(param(request, "mode"))) {
			BoardDAO.deleteNotice(noticeId);
			AdminDAO.adminLog(adminId, "NOTICE_DELETE", "notice", noticeId, "삭제");
			flash(request, "공지를 삭제했습니다.");
			return;
		}
		if (isEmpty(title) || title.length() > 200) {
			throw new Fail("제목을 200자 이내로 입력하세요.");
		}
		if (isEmpty(content)) {
			throw new Fail("내용을 입력하세요.");
		}
		if (BoardDAO.saveNotice(noticeId, title, content) == 0) {
			throw new Fail("공지를 찾을 수 없습니다.");
		}
		if (noticeId > 0) {
			AdminDAO.adminLog(adminId, "NOTICE_UPDATE", "notice", noticeId, "수정: " + title);
			flash(request, "공지를 수정했습니다.");
		} else {
			AdminDAO.adminLog(adminId, "NOTICE_CREATE", "notice", null, "등록: " + title);
			flash(request, "공지를 등록했습니다.");
		}
	}

	private void answerQna(HttpServletRequest request, int adminId) throws SQLException {
		String answer = param(request, "answer");
		if (isEmpty(answer)) {
			throw new Fail("답변 내용을 입력하세요.");
		}
		if (answer.length() > 1000) {
			throw new Fail("답변은 1000자 이내로 입력하세요.");
		}
		int qnaId = intParam(request, "qnaId", 0);
		DB.begin();
		try {
			if (BoardDAO.answer(qnaId, answer) == 0) {
				throw new Fail("문의를 찾을 수 없습니다.");
			}
			AdminDAO.adminLog(adminId, "QNA_ANSWER", "qna", qnaId, "답변 등록");
			DB.commit();
		} finally {
			DB.end();
		}
		flash(request, "답변을 등록했습니다.");
	}

	private void deleteReview(HttpServletRequest request, int adminId) throws SQLException {
		int reviewId = intParam(request, "reviewId", 0);
		Review review = BoardDAO.review(reviewId);
		if (review == null) {
			throw new Fail("리뷰를 찾을 수 없습니다.");
		}
		BoardDAO.deleteReview(reviewId, 0);
		AdminDAO.adminLog(adminId, "REVIEW_DELETE", "review", reviewId,
				"삭제: " + review.getProductName() + " / 작성자 " + review.getMemberName());
		flash(request, "리뷰를 삭제했습니다.");
	}
}
