package shop.dao;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* 관리 기능 — 감사 로그 (admin_log) · 대시보드 통계 */

public class AdminDAO {

	/* ---------- 감사 로그 ---------- */

	/* 관리자 행위 기록 — detail 은 500자까지만 남긴다 */
	public static void adminLog(int adminId, String action, String table, Integer targetId, String detail)
			throws SQLException {
		if (detail != null && detail.length() > 500) {
			detail = detail.substring(0, 500);
		}
		DB.update("INSERT INTO admin_log (member_id, action, target_table, target_id, detail) VALUES (?, ?, ?, ?, ?)",
				adminId, action, table, targetId, detail);
	}

	/* ---------- 대시보드 ---------- */

	public static Map<String, Object> summary() throws SQLException {
		return DB.maps("SELECT"
			+ " (SELECT COUNT(*) FROM member WHERE status = 'ACTIVE') AS member_count,"
			+ " (SELECT COUNT(*) FROM product WHERE status = '판매중' AND stock > 0) AS product_count,"
			+ " (SELECT COUNT(*) FROM product WHERE status = '판매중' AND stock = 0) AS soldout_count,"
			+ " (SELECT COUNT(*) FROM orders WHERE order_status = '정상') AS order_count,"
			+ " (SELECT COUNT(*) FROM orders WHERE order_status = '정상' AND DATE(ordered_at) = CURDATE()) AS today_order_count,"
			+ " (SELECT IFNULL(SUM(total_price + delivery_fee), 0) FROM orders"
			+ "   WHERE order_status = '정상' AND DATE(ordered_at) = CURDATE()) AS today_amount,"
			+ " (SELECT COUNT(*) FROM qna WHERE answered_at IS NULL) AS qna_waiting").get(0);
	}

	/* 최근 n일 매출 — 오늘부터 거꾸로, 주문이 없는 날은 0 */
	public static List<Map<String, Object>> salesDaily(int days) throws SQLException {
		Map<String, Map<String, Object>> byDate = new LinkedHashMap<String, Map<String, Object>>();
		for (Map<String, Object> row : DB.maps("SELECT * FROM v_sales_daily WHERE sales_date >= CURDATE() - INTERVAL ? DAY",
				days - 1)) {
			byDate.put(String.valueOf(row.get("salesDate")), row);
		}
		LocalDate today = LocalDate.now();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < days; i++) {
			Date day = Date.valueOf(today.minusDays(i));
			Map<String, Object> row = byDate.get(day.toString());
			list.add(row == null ? zeroSales(day) : row);
		}
		return list;
	}

	/* from ~ to 일별 매출 — 날짜 오름차순, 주문이 없는 날은 0 (v_sales_daily 를 읽기만 한다) */
	public static List<Map<String, Object>> salesBetween(LocalDate from, LocalDate to) throws SQLException {
		Map<String, Map<String, Object>> byDate = new LinkedHashMap<String, Map<String, Object>>();
		for (Map<String, Object> row : DB.maps("SELECT * FROM v_sales_daily WHERE sales_date BETWEEN ? AND ?",
				Date.valueOf(from), Date.valueOf(to))) {
			byDate.put(String.valueOf(row.get("salesDate")), row);
		}
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
			Map<String, Object> row = byDate.get(d.toString());
			list.add(row == null ? zeroSales(Date.valueOf(d)) : row);
		}
		return list;
	}

	/*
	  from ~ to 상품별 매출 — 모든 상품(판매 0건 포함)의 판매 포 수 · 주문 건수 · 매출(단가 × 포 수)과 현재 재고.
	  정상 주문만 센다. sort: amount(매출순, 기본) · quantity(판매량순) · stock(재고 적은 순)
	*/
	public static List<Map<String, Object>> productSales(LocalDate from, LocalDate to, String sort) throws SQLException {
		String order = "quantity".equals(sort) ? "quantity DESC" : "stock".equals(sort) ? "p.stock" : "amount DESC";
		return DB.maps("SELECT p.product_id, p.name, p.product_type, p.price, p.stock, p.status, c.name AS category_name,"
			+ " IFNULL(s.order_count, 0) AS order_count, IFNULL(s.quantity, 0) AS quantity, IFNULL(s.amount, 0) AS amount"
			+ " FROM product p JOIN category c ON c.category_id = p.category_id"
			+ " LEFT JOIN (SELECT oi.product_id, COUNT(DISTINCT oi.order_id) AS order_count,"
			+ "   SUM(oi.quantity) AS quantity, SUM(oi.price * oi.quantity) AS amount"
			+ "   FROM order_item oi JOIN orders o ON o.order_id = oi.order_id"
			+ "   WHERE o.order_status = '정상' AND o.ordered_at >= ? AND o.ordered_at < ?"
			+ "   GROUP BY oi.product_id) s ON s.product_id = p.product_id"
			+ " ORDER BY " + order + ", p.product_id",
			Date.valueOf(from), Date.valueOf(to.plusDays(1)));
	}

	/* 첫 매출일 — 매출이 하나도 없으면 null */
	public static LocalDate firstSalesDate() throws SQLException {
		String first = DB.text("SELECT MIN(sales_date) FROM v_sales_daily");
		return first == null ? null : LocalDate.parse(first);
	}

	/* 주문이 없는 날의 빈 매출 행 */
	private static Map<String, Object> zeroSales(Date day) {
		Map<String, Object> row = new LinkedHashMap<String, Object>();
		row.put("salesDate", day);
		row.put("orderCount", 0);
		row.put("goodsAmount", 0);
		row.put("deliveryAmount", 0);
		row.put("totalAmount", 0);
		return row;
	}

	/* 배송 단계별 주문 수 — 0건인 단계도 보여준다 */
	public static List<Map<String, Object>> deliveryCounts() throws SQLException {
		Map<String, Object> counts = new LinkedHashMap<String, Object>();
		for (String step : OrderDAO.FLOW) {
			counts.put(step, 0);
		}
		for (Map<String, Object> row : DB.maps("SELECT * FROM v_delivery_status_count")) {
			counts.put((String) row.get("deliveryStatus"), row.get("orderCount"));
		}
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		for (Map.Entry<String, Object> e : counts.entrySet()) {
			Map<String, Object> row = new LinkedHashMap<String, Object>();
			row.put("deliveryStatus", e.getKey());
			row.put("orderCount", e.getValue());
			list.add(row);
		}
		return list;
	}

	public static List<Map<String, Object>> lowStock() throws SQLException {
		return DB.maps("SELECT * FROM v_low_stock ORDER BY stock, product_id");
	}
}
