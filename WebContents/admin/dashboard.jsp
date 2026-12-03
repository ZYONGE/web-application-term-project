<%@ include file="../common/header.jsp" %>
<%@ include file="../common/adminnav.jsp" %>
<h2>대시보드</h2>
<%-- 핵심 지표 — 처리할 일이 남은 칸(미답변 문의)은 주황으로 --%>
<ul class="admin_kpi">
	<li>
		<span class="admin_kpi_label">오늘 주문</span>
		<strong class="admin_kpi_value">${summary.todayOrderCount}<small>건</small></strong>
		<span class="admin_kpi_sub">매출 <fmt:formatNumber value="${summary.todayAmount}" pattern="#,##0" />원</span>
	</li>
	<li class="${summary.qnaWaiting > 0 ? 'admin_kpi_alert' : ''}">
		<a href="${ctx}/admin/qna">
			<span class="admin_kpi_label">미답변 문의</span>
			<strong class="admin_kpi_value">${summary.qnaWaiting}<small>건</small></strong>
			<span class="admin_kpi_sub">${summary.qnaWaiting > 0 ? '답변하러 가기 →' : '모두 답변함'}</span>
		</a>
	</li>
	<li>
		<span class="admin_kpi_label">정상 주문 (누적)</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${summary.orderCount}" pattern="#,##0" /><small>건</small></strong>
	</li>
	<li>
		<span class="admin_kpi_label">판매중 상품</span>
		<strong class="admin_kpi_value">${summary.productCount}<small>개</small></strong>
		<c:if test="${summary.soldoutCount > 0}"><span class="admin_kpi_sub">재고 0 으로 숨겨진 상품 ${summary.soldoutCount}개 별도</span></c:if>
	</li>
	<li>
		<span class="admin_kpi_label">활동 회원</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${summary.memberCount}" pattern="#,##0" /><small>명</small></strong>
	</li>
</ul>

<h3>배송 단계 (정상 주문)</h3>
<ol class="admin_flow">
	<c:forEach var="d" items="${deliveryCounts}">
		<li class="${d.orderCount == 0 ? 'admin_flow_zero' : ''}">
			<a href="${ctx}/admin/orders?deliveryStatus=${d.deliveryStatus}&orderStatus=정상">
				<span class="admin_badge" data-state="${d.deliveryStatus}"><c:out value="${d.deliveryStatus}" /></span>
				<strong>${d.orderCount}</strong>
			</a>
		</li>
	</c:forEach>
</ol>

<div class="admin_grid">
	<section class="admin_card">
		<h3>최근 7일 매출 <a class="admin_more" href="${ctx}/admin/sales">기간별 매출 · 추이 보기 →</a></h3>
		<table class="listtable">
			<thead class="listtable_head">
				<tr><th>일자</th><th class="col_num">주문수</th><th class="col_price">상품금액</th><th class="col_price">배송비</th><th class="col_total">합계</th></tr>
			</thead>
			<tbody>
				<c:forEach var="s" items="${salesDaily}">
					<c:set var="sumOrders" value="${sumOrders + s.orderCount}" />
					<c:set var="sumTotal" value="${sumTotal + s.totalAmount}" />
					<tr>
						<td><fmt:formatDate value="${s.salesDate}" pattern="MM-dd (E)" /></td>
						<td class="col_num">${s.orderCount}</td>
						<td class="col_price"><fmt:formatNumber value="${s.goodsAmount}" pattern="#,##0" /></td>
						<td class="col_price"><fmt:formatNumber value="${s.deliveryAmount}" pattern="#,##0" /></td>
						<td class="col_total"><fmt:formatNumber value="${s.totalAmount}" pattern="#,##0" /></td>
					</tr>
				</c:forEach>
				<c:if test="${empty salesDaily}"><tr><td colspan="5" class="empty">매출 데이터가 없습니다.</td></tr></c:if>
			</tbody>
			<c:if test="${not empty salesDaily}">
				<tfoot>
					<tr><td>7일 합계</td><td class="col_num">${sumOrders}</td><td></td><td></td>
					    <td class="col_total"><fmt:formatNumber value="${sumTotal}" pattern="#,##0" />원</td></tr>
				</tfoot>
			</c:if>
		</table>
	</section>

	<section class="admin_card">
		<h3>재고 부족 <span class="admin_sub">기준 ${lowStockThreshold}포 이하</span></h3>
		<table class="listtable">
			<thead class="listtable_head">
				<tr><th>상품</th><th class="col_num">재고</th><th>상태</th></tr>
			</thead>
			<tbody>
				<c:forEach var="p" items="${lowStock}">
					<tr>
						<td>
							<a href="${ctx}/admin/products?editId=${p.productId}"><c:out value="${p.name}" /></a>
							<span class="admin_sub"><c:out value="${p.categoryName}" /></span>
						</td>
						<td class="col_num"><span class="admin_low">${p.stock}</span>포</td>
						<td><span class="admin_badge" data-state="${p.stock == 0 ? '품절' : '재고부족'}">${p.stock == 0 ? '품절 · 숨겨짐' : '재고부족'}</span>
							<c:if test="${p.status == '숨김'}"><span class="admin_badge" data-state="숨김">숨김</span></c:if></td>
					</tr>
				</c:forEach>
				<c:if test="${empty lowStock}"><tr><td colspan="3" class="empty">재고 부족 상품이 없습니다.</td></tr></c:if>
			</tbody>
		</table>
	</section>
</div>
<%@ include file="../common/footer.jsp" %>
