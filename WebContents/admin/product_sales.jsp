<%@ include file="../common/header.jsp" %>
<%@ include file="../common/adminnav.jsp" %>
<h2>상품별 매출</h2>
<%-- 기간 선택 — 매출 분석과 같은 기간 규칙 (AdminServlet.salesPage), 정렬은 그대로 유지 --%>
<c:set var="base" value="${ctx}/admin/product-sales?sort=${sort}" />
<form class="admin_filter" action="${ctx}/admin/product-sales" method="get">
	<div class="admin_range">
		<a class="btn btn_small ${range == '7' ? 'on' : ''}" href="${base}&range=7">7일</a>
		<a class="btn btn_small ${range == '30' ? 'on' : ''}" href="${base}&range=30">30일</a>
		<a class="btn btn_small ${range == '90' ? 'on' : ''}" href="${base}&range=90">90일</a>
		<a class="btn btn_small ${range == 'month' ? 'on' : ''}" href="${base}&range=month">이번 달</a>
		<a class="btn btn_small ${range == 'lastmonth' ? 'on' : ''}" href="${base}&range=lastmonth">지난 달</a>
		<a class="btn btn_small ${range == 'all' ? 'on' : ''}" href="${base}&range=all">전체</a>
	</div>
	<input type="hidden" name="range" value="custom">
	<input type="hidden" name="sort" value="${sort}">
	<label for="psFrom">직접 선택</label>
	<input type="date" id="psFrom" name="from" value="${from}">
	<span>~</span>
	<input type="date" id="psTo" name="to" value="${to}">
	<button type="submit" class="btn ${range == 'custom' ? 'btn_primary' : ''}">조회</button>
</form>
<p class="admin_count"><strong>${from} ~ ${to}</strong> (${days}일) · 정상 주문 기준, 취소 주문 제외 · 매출 = 1포 단가 × 판매 포 수 (배송비 제외)</p>

<%-- 기간 합계 --%>
<ul class="admin_kpi admin_kpi_4">
	<li>
		<span class="admin_kpi_label">상품 매출 합계</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${productTotal.amount}" pattern="#,##0" /><small>원</small></strong>
		<span class="admin_kpi_sub">배송비 제외</span>
	</li>
	<li>
		<span class="admin_kpi_label">판매 수량</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${productTotal.quantity}" pattern="#,##0" /><small>포</small></strong>
		<span class="admin_kpi_sub">하루 평균 <fmt:formatNumber value="${productTotal.quantity / days}" pattern="#,##0.0" />포</span>
	</li>
	<li>
		<span class="admin_kpi_label">팔린 상품</span>
		<strong class="admin_kpi_value">${productTotal.sold}<small>개</small></strong>
		<span class="admin_kpi_sub">이 기간 판매 0건 ${productTotal.unsold}개</span>
	</li>
	<li>
		<span class="admin_kpi_label">재고 주의</span>
		<strong class="admin_kpi_value">${productTotal.soldout + productTotal.low}<small>개</small></strong>
		<span class="admin_kpi_sub">품절 ${productTotal.soldout} · 부족(${lowStockThreshold}포 이하) ${productTotal.low}</span>
	</li>
</ul>

<section class="admin_card">
	<h3>상품별 매출 · 재고
		<span class="admin_sub">재고 소진 예상 = 현재 재고 ÷ 이 기간 하루 평균 판매량</span></h3>
	<div class="admin_range admin_sort">
		<c:set var="sortBase" value="${ctx}/admin/product-sales?range=${range}&from=${from}&to=${to}" />
		<a class="btn btn_small ${sort != 'quantity' && sort != 'stock' ? 'on' : ''}" href="${sortBase}&sort=amount">매출순</a>
		<a class="btn btn_small ${sort == 'quantity' ? 'on' : ''}" href="${sortBase}&sort=quantity">판매량순</a>
		<a class="btn btn_small ${sort == 'stock' ? 'on' : ''}" href="${sortBase}&sort=stock">재고 적은 순</a>
	</div>
	<div class="admin_scroll">
		<table class="listtable">
			<thead class="listtable_head">
				<tr><th class="col_id">순위</th><th>상품</th><th class="col_price">단가</th><th class="col_num">주문</th><th class="col_num">판매(포)</th>
				    <th class="col_total">매출</th><th>매출 비중</th><th class="col_num">재고</th><th class="col_num">소진 예상</th><th>상태</th></tr>
			</thead>
			<tbody>
				<c:forEach var="p" items="${products}" varStatus="st">
					<tr class="${p.quantity == 0 ? 'admin_zero' : ''}">
						<td class="col_id">${st.count}</td>
						<td>
							<a href="${ctx}/admin/products?editId=${p.productId}"><c:out value="${p.name}" /></a>
							<c:if test="${p.productType == 'TRACK'}"><span class="admin_badge" data-state="트랙">트랙</span></c:if>
							<span class="admin_sub"><c:out value="${p.categoryName}" /></span>
						</td>
						<td class="col_price"><fmt:formatNumber value="${p.price}" pattern="#,##0" /></td>
						<td class="col_num">${p.orderCount}</td>
						<td class="col_num"><fmt:formatNumber value="${p.quantity}" pattern="#,##0" /></td>
						<td class="col_total"><fmt:formatNumber value="${p.amount}" pattern="#,##0" /></td>
						<td><span class="admin_share"><span style="width: ${p.share}%"></span></span> ${p.share}%</td>
						<td class="col_num"><span class="${p.stock <= lowStockThreshold ? 'admin_low' : ''}">${p.stock}</span>포</td>
						<td class="col_num">
							<c:choose>
								<c:when test="${empty p.daysLeft}">-</c:when>
								<c:otherwise><span class="${p.daysLeft <= 14 ? 'admin_low' : ''}">약 ${p.daysLeft}일</span></c:otherwise>
							</c:choose>
						</td>
						<td>
							<c:choose>
								<c:when test="${p.stock == 0}"><span class="admin_badge" data-state="품절">품절</span></c:when>
								<c:when test="${p.stock <= lowStockThreshold}"><span class="admin_badge" data-state="재고부족">재고부족</span></c:when>
								<c:otherwise><span class="admin_badge" data-state="판매중">정상</span></c:otherwise>
							</c:choose>
							<c:if test="${p.status == '숨김'}"><span class="admin_badge" data-state="숨김">숨김</span></c:if>
						</td>
					</tr>
				</c:forEach>
				<c:if test="${empty products}"><tr><td colspan="10" class="empty">등록된 상품이 없습니다.</td></tr></c:if>
			</tbody>
			<tfoot>
				<tr><td></td><td>기간 합계</td><td></td><td></td>
				    <td class="col_num"><fmt:formatNumber value="${productTotal.quantity}" pattern="#,##0" /></td>
				    <td class="col_total"><fmt:formatNumber value="${productTotal.amount}" pattern="#,##0" />원</td>
				    <td colspan="4"></td></tr>
			</tfoot>
		</table>
	</div>
</section>
<%@ include file="../common/footer.jsp" %>
