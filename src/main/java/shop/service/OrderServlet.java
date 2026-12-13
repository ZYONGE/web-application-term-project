package shop.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import shop.dao.AdminDAO;
import shop.dao.CartDAO;
import shop.dao.ConfigDAO;
import shop.dao.DB;
import shop.dao.MemberDAO;
import shop.dao.OrderDAO;
import shop.dao.ProductDAO;
import shop.model.Item;
import shop.model.Order;
import shop.model.Product;

/* 주문서 · 결제 · 토스 결제(카드 · 간편결제) · 주문 완료 · 주문 내역 · 주문 상세 · 주문 취소 */
@WebServlet({ "/order/form", "/order/pay", "/order/toss/success", "/order/toss/fail", "/order/complete",
		"/order/list", "/order/view", "/order/cancel" })
public class OrderServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;

	/* 토스 결제창을 여는 동안 주문서 입력값을 담아 두는 세션 이름 */
	private static final String TOSS_FORM = "tossForm";

	/* 주문서 입력 칸 */
	private static final String[] FORM_FIELDS = { "receiver", "receiverPhone", "zipcode", "addr1", "addr2",
			"deliveryMemo", "method" };

	@Override
	protected void get(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException, SQLException {
		int memberId = loginId(request);
		int orderId = intParam(request, "orderId", 0);
		switch (request.getServletPath()) {
		case "/order/form":
			List<Item> items = new ArrayList<Item>();
			for (Item item : CartDAO.cart(memberId, true)) {
				if (item.isOrderable()) {
					items.add(item);
				}
			}
			if (items.isEmpty()) {
				flashError(request, "주문할 수 있는 상품이 없습니다.");
				redirect(request, response, "/cart/list");
				return;
			}
			int total = CartServlet.sumOrderable(items);
			int fee = ConfigDAO.deliveryFee(total);
			request.setAttribute("items", items);
			request.setAttribute("totalPrice", total);
			request.setAttribute("deliveryFee", fee);
			request.setAttribute("payAmount", total + fee);
			request.setAttribute("member", loginMember(request));
			request.setAttribute("defaultAddr", MemberDAO.defaultAddress(memberId));
			request.setAttribute("addresses", MemberDAO.addresses(memberId));
			request.setAttribute("warnings", CartServlet.warnings(items));
			render(request, response, "order/form", "주문서");
			return;
		case "/order/list":
			request.setAttribute("pageData", OrderDAO.myOrders(memberId, intParam(request, "page", 1), 10));
			request.setAttribute("pageUrl", "/order/list?");
			render(request, response, "order/list", "주문 내역");
			return;
		case "/order/toss/success":
			tossSuccess(request, response, memberId);
			return;
		case "/order/toss/fail":
			request.getSession().removeAttribute(TOSS_FORM);
			flashError(request, "결제가 취소되었거나 실패했습니다.");
			redirect(request, response, "/order/form");
			return;
		case "/order/complete":
			/* 방금 결제한 주문일 때만 "완료" 화면 — 아니면 주문 상세로 */
			Object justPaid = request.getSession().getAttribute("justPaidOrderId");
			if (justPaid == null || (Integer) justPaid != orderId) {
				redirect(request, response, "/order/view?orderId=" + orderId);
				return;
			}
			request.getSession().removeAttribute("justPaidOrderId");
		}
		Order order = OrderDAO.detail(orderId, memberId);
		if (order == null) {
			flashError(request, "주문을 찾을 수 없습니다.");
			redirect(request, response, "/order/list");
			return;
		}
		request.setAttribute("order", order);
		if (request.getServletPath().equals("/order/complete")) {
			render(request, response, "order/complete", "주문 완료");
		} else {
			render(request, response, "order/view", "주문 상세");
		}
	}

	@Override
	protected void post(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException, SQLException {
		int orderId = intParam(request, "orderId", 0);
		String path = request.getServletPath();
		if (path.equals("/order/cancel")) {
			try {
				cancel(orderId, loginId(request), false);
				flash(request, "주문을 취소했습니다. 재고가 복구되었습니다.");
			} catch (Fail e) {
				flashError(request, e.getMessage());
			}
			redirect(request, response, "/order/view?orderId=" + orderId);
		} else if (path.equals("/order/pay")) {
			try {
				Map<String, String> form = orderForm(request);
				if (TossPay.ready()) {
					tossCheckout(request, response, form, loginId(request));
					return;
				}
				orderId = pay(form, loginId(request));
				request.getSession().setAttribute("justPaidOrderId", orderId);
				redirect(request, response, "/order/complete?orderId=" + orderId);
			} catch (Fail e) {
				flashError(request, e.getMessage());
				redirect(request, response, "/order/form");
			}
		} else {
			redirect(request, response, "/order/list");
		}
	}

	/*
	  결제 — 한 트랜잭션으로
	    주문 저장 → 주문 상품 저장 · 재고 빼기 → 결제 · 배송 시작 → 장바구니 비우기
	  중간에 하나라도 실패하면 전부 되돌린다.
	*/
	private int pay(Map<String, String> form, int memberId) throws SQLException {
		check(form);
		DB.begin();
		try {
			List<Item> cart = CartDAO.cart(memberId, false);
			if (cart.isEmpty()) {
				throw new Fail("장바구니가 비어 있습니다.");
			}
			if (noneOrderable(cart)) {
				throw new Fail("주문할 수 있는 상품이 없습니다.");
			}
			int total = CartServlet.sumOrderable(cart);
			int fee = ConfigDAO.deliveryFee(total);
			int orderId = OrderDAO.insertOrder(memberId, total, fee, form.get("receiver"), form.get("receiverPhone"),
					form.get("zipcode"), form.get("addr1"), form.get("addr2"), form.get("deliveryMemo"));
			for (Item item : cart) {
				if (!item.isOrderable()) {
					continue;
				}
				OrderDAO.insertItem(orderId, item, item.isTrack() ? snapshot(item.getProductId()) : null);
				if (ProductDAO.decreaseStock(item.getProductId(), item.getQuantity()) == 0) {
					throw new Fail("'" + item.getProductName() + "' 의 재고가 부족합니다. 장바구니를 다시 확인하세요.");
				}
			}
			OrderDAO.insertPaymentAndDelivery(orderId, form.get("method"), total + fee, form.get("paymentKey"));
			CartDAO.clear(memberId);
			DB.commit();
			return orderId;
		} finally {
			DB.end();
		}
	}

	/* 주문서 입력값을 Map 으로 (토스 결제창을 다녀오는 동안 세션에 담아 둔다) */
	private Map<String, String> orderForm(HttpServletRequest request) {
		Map<String, String> form = new HashMap<String, String>();
		for (String name : FORM_FIELDS) {
			form.put(name, param(request, name));
		}
		return form;
	}

	/* 주문서 입력값 검사 */
	private static void check(Map<String, String> form) {
		String receiver = form.get("receiver");
		String phone = form.get("receiverPhone");
		String method = form.get("method");
		if (isEmpty(receiver)) {
			throw new Fail("받는 사람을 입력하세요.");
		}
		if (isEmpty(phone)) {
			throw new Fail("연락처를 입력하세요.");
		}
		if (isEmpty(form.get("zipcode")) || isEmpty(form.get("addr1"))) {
			throw new Fail("배송 주소를 입력하세요.");
		}
		if (!"카드".equals(method) && !"간편결제".equals(method)) {
			throw new Fail("결제 수단을 선택하세요.");
		}
	}

	/* 지금 장바구니의 결제 금액 (상품 합계 + 배송비) */
	private static int amountNow(List<Item> cart) throws SQLException {
		int total = CartServlet.sumOrderable(cart);
		return total + ConfigDAO.deliveryFee(total);
	}

	/* 토스 결제 1단계 — 입력값을 세션에 담고 토스 결제창 화면으로 */
	private void tossCheckout(HttpServletRequest request, HttpServletResponse response, Map<String, String> form,
			int memberId) throws ServletException, IOException, SQLException {
		check(form);
		List<Item> items = new ArrayList<Item>();
		for (Item item : CartDAO.cart(memberId, false)) {
			if (item.isOrderable()) {
				items.add(item);
			}
		}
		if (items.isEmpty()) {
			throw new Fail("주문할 수 있는 상품이 없습니다.");
		}
		String name = items.get(0).getProductName() + (items.size() > 1 ? " 외 " + (items.size() - 1) + "건" : "");
		form.put("tossOrderId", UUID.randomUUID().toString());
		form.put("amount", String.valueOf(amountNow(items)));
		request.getSession().setAttribute(TOSS_FORM, form);
		request.setAttribute("clientKey", TossPay.CLIENT_KEY);
		request.setAttribute("tossOrderId", form.get("tossOrderId"));
		request.setAttribute("amount", Integer.parseInt(form.get("amount")));
		request.setAttribute("orderName", name.length() <= 100 ? name : name.substring(0, 100));
		render(request, response, "order/toss", "결제");
	}

	/*
	  토스 결제 2단계 — 토스가 돌려보낸 값 확인 → 승인 API → 주문 저장.
	  승인 뒤 주문 저장이 실패하면(재고 부족 등) 결제를 취소한다.
	*/
	@SuppressWarnings("unchecked")
	private void tossSuccess(HttpServletRequest request, HttpServletResponse response, int memberId)
			throws IOException, SQLException {
		Map<String, String> form = (Map<String, String>) request.getSession().getAttribute(TOSS_FORM);
		request.getSession().removeAttribute(TOSS_FORM);
		String paymentKey = param(request, "paymentKey");
		if (form == null || isEmpty(paymentKey) || !form.get("tossOrderId").equals(param(request, "orderId"))
				|| !form.get("amount").equals(param(request, "amount"))) {
			flashError(request, "결제 정보가 주문과 맞지 않습니다. 다시 주문해 주세요.");
			redirect(request, response, "/order/form");
			return;
		}
		int amount = Integer.parseInt(form.get("amount"));
		if (amountNow(CartDAO.cart(memberId, false)) != amount) {
			flashError(request, "결제하는 동안 장바구니가 바뀌었습니다. 다시 결제해 주세요.");
			redirect(request, response, "/order/form");
			return;
		}
		String paidBy = TossPay.confirm(paymentKey, form.get("tossOrderId"), amount);
		if (paidBy == null) {
			flashError(request, "결제 승인에 실패했습니다. 다시 시도해 주세요.");
			redirect(request, response, "/order/form");
			return;
		}
		form.put("method", "간편결제".equals(paidBy) ? "간편결제" : "카드");
		form.put("paymentKey", paymentKey);
		try {
			int orderId = pay(form, memberId);
			request.getSession().setAttribute("justPaidOrderId", orderId);
			redirect(request, response, "/order/complete?orderId=" + orderId);
		} catch (Fail e) {
			TossPay.cancel(paymentKey, e.getMessage());
			flashError(request, e.getMessage() + " (결제는 취소되었습니다)");
			redirect(request, response, "/order/form");
		} catch (SQLException e) {
			TossPay.cancel(paymentKey, "주문 저장 실패");
			throw e;
		}
	}

	private static boolean noneOrderable(List<Item> cart) {
		for (Item item : cart) {
			if (item.isOrderable()) {
				return false;
			}
		}
		return true;
	}

	/* 트랙 구성 기록 — "종합비타민 + 오메가3" (주문 뒤 트랙 구성이 바뀌어도 남는다) */
	private static String snapshot(int trackId) throws SQLException {
		Product track = new Product();
		track.setTrackItems(ProductDAO.trackItems(trackId));
		String names = track.getItemNames();
		if (names.isEmpty()) {
			return "(구성 없음)";
		}
		return names.length() <= 500 ? names : names.substring(0, 500);
	}

	/*
	  주문 취소 (회원 · 관리자 공용) — 발송 전(결제완료 · 상품준비)만.
	  주문 취소 + 결제 환불 + 재고 되돌리기를 한 트랜잭션으로.
	  토스로 결제한 주문은 토스 결제도 취소하고, 토스가 거절하면 전부 되돌린다.
	*/
	static void cancel(int orderId, int actorId, boolean admin) throws SQLException {
		Order order = OrderDAO.detail(orderId, 0);
		if (order == null) {
			throw new Fail("주문을 찾을 수 없습니다.");
		}
		if (!admin && order.getMemberId() != actorId) {
			throw new Fail("본인의 주문만 취소할 수 있습니다.");
		}
		if (!"정상".equals(order.getOrderStatus())) {
			throw new Fail("이미 취소된 주문입니다.");
		}
		if (order.getDeliveryStatus() == null) {
			throw new Fail("배송 정보가 없어 취소할 수 없습니다.");
		}
		if (!order.isCancelable()) {
			throw new Fail("이미 발송된 주문은 취소할 수 없습니다. (현재 " + order.getDeliveryStatus() + ")");
		}
		DB.begin();
		try {
			if (OrderDAO.setOrderStatus(orderId, true) == 0) {
				throw new Fail("이미 취소된 주문입니다.");
			}
			OrderDAO.setPayStatus(orderId, true);
			for (Item item : order.getItems()) {
				ProductDAO.increaseStock(item.getProductId(), item.getQuantity());
			}
			String paymentKey = OrderDAO.paymentKey(orderId);
			if (paymentKey != null && !TossPay.cancel(paymentKey, "주문 취소")) {
				throw new Fail("토스 결제 취소에 실패했습니다. 잠시 후 다시 시도해 주세요.");
			}
			if (admin) {
				AdminDAO.adminLog(actorId, "ORDER_CANCEL", "orders", orderId,
						"주문 " + order.getOrderNo() + " 취소 · 재고 " + order.getItems().size() + "건 복구");
			}
			DB.commit();
		} finally {
			DB.end();
		}
	}
}
