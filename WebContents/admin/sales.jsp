<%@ include file="../common/header.jsp" %>
<%@ include file="../common/adminnav.jsp" %>
<h2>매출 분석</h2>
<%-- 기간 선택 — 미리 정한 기간은 링크, 직접 고르기는 from ~ to (AdminServlet.salesPage) --%>
<form class="admin_filter" action="${ctx}/admin/sales" method="get">
	<div class="admin_range">
		<a class="btn btn_small ${range == '7' ? 'on' : ''}" href="${ctx}/admin/sales?range=7">7일</a>
		<a class="btn btn_small ${range == '30' ? 'on' : ''}" href="${ctx}/admin/sales?range=30">30일</a>
		<a class="btn btn_small ${range == '90' ? 'on' : ''}" href="${ctx}/admin/sales?range=90">90일</a>
		<a class="btn btn_small ${range == 'month' ? 'on' : ''}" href="${ctx}/admin/sales?range=month">이번 달</a>
		<a class="btn btn_small ${range == 'lastmonth' ? 'on' : ''}" href="${ctx}/admin/sales?range=lastmonth">지난 달</a>
		<a class="btn btn_small ${range == 'all' ? 'on' : ''}" href="${ctx}/admin/sales?range=all">전체</a>
	</div>
	<input type="hidden" name="range" value="custom">
	<label for="salesFrom">직접 선택</label>
	<input type="date" id="salesFrom" name="from" value="${from}">
	<span>~</span>
	<input type="date" id="salesTo" name="to" value="${to}">
	<button type="submit" class="btn ${range == 'custom' ? 'btn_primary' : ''}">조회</button>
</form>
<p class="admin_count"><strong>${from} ~ ${to}</strong> (${days}일) · 정상 주문 기준, 취소 주문 제외</p>

<%-- 기간 합계 — 총 매출은 바로 앞 같은 길이 기간과 비교한다 --%>
<ul class="admin_kpi admin_kpi_4">
	<li>
		<span class="admin_kpi_label">총 매출</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${total.totalAmount}" pattern="#,##0" /><small>원</small></strong>
		<span class="admin_kpi_sub">
			<c:choose>
				<c:when test="${empty changeRate}">직전 ${days}일 매출 없음 · 비교 불가</c:when>
				<c:otherwise>
					직전 ${days}일 대비
					<span class="admin_delta ${changeRate >= 0 ? 'admin_delta_up' : 'admin_delta_down'}">${changeRate >= 0 ? '▲' : '▼'} <fmt:formatNumber value="${changeRate >= 0 ? changeRate : -changeRate}" pattern="#,##0.0" />%</span>
					(<fmt:formatNumber value="${prev.totalAmount}" pattern="#,##0" />원)
				</c:otherwise>
			</c:choose>
		</span>
	</li>
	<li>
		<span class="admin_kpi_label">주문 수</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${total.orderCount}" pattern="#,##0" /><small>건</small></strong>
		<span class="admin_kpi_sub">주문 있는 날 ${total.activeDays}일 / ${days}일</span>
	</li>
	<li>
		<span class="admin_kpi_label">평균 주문 금액</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${total.avgOrder}" pattern="#,##0" /><small>원</small></strong>
		<span class="admin_kpi_sub">총 매출 ÷ 주문 수</span>
	</li>
	<li>
		<span class="admin_kpi_label">상품금액 · 배송비</span>
		<strong class="admin_kpi_value"><fmt:formatNumber value="${total.goodsAmount}" pattern="#,##0" /><small>원</small></strong>
		<span class="admin_kpi_sub">배송비 <fmt:formatNumber value="${total.deliveryAmount}" pattern="#,##0" />원 별도</span>
	</li>
</ul>

<%-- 추이 그래프 — js/sales.js 가 아래 표의 data-* 를 읽어 그린다 (표가 곧 그래프의 원본 · 대체 텍스트) --%>
<section class="admin_card">
	<h3>일별 매출 추이 <span class="admin_sub">합계(상품금액 + 배송비) · 점에 마우스를 올리거나 ← → 키로 날짜별 값 확인</span></h3>
	<div class="admin_chart" id="salesChart" tabindex="0" role="img"
	     aria-label="${from} 부터 ${to} 까지 일별 매출 추이. 정확한 값은 아래 일별 매출 표에 있습니다."></div>
</section>

<section class="admin_card">
	<h3>일별 매출</h3>
	<div class="admin_scroll">
		<table class="listtable" id="salesTable">
			<thead class="listtable_head">
				<tr><th>일자</th><th class="col_num">주문수</th><th class="col_price">상품금액</th><th class="col_price">배송비</th><th class="col_total">합계</th></tr>
			</thead>
			<tbody>
				<c:forEach var="s" items="${daily}">
					<tr class="${s.orderCount == 0 ? 'admin_zero' : ''}"
					    data-date="<fmt:formatDate value='${s.salesDate}' pattern='MM-dd (E)' />" data-amount="${s.totalAmount}" data-orders="${s.orderCount}">
						<td><fmt:formatDate value="${s.salesDate}" pattern="yyyy-MM-dd (E)" /></td>
						<td class="col_num">${s.orderCount}</td>
						<td class="col_price"><fmt:formatNumber value="${s.goodsAmount}" pattern="#,##0" /></td>
						<td class="col_price"><fmt:formatNumber value="${s.deliveryAmount}" pattern="#,##0" /></td>
						<td class="col_total"><fmt:formatNumber value="${s.totalAmount}" pattern="#,##0" /></td>
					</tr>
				</c:forEach>
			</tbody>
			<tfoot>
				<tr><td>기간 합계</td>
				    <td class="col_num"><fmt:formatNumber value="${total.orderCount}" pattern="#,##0" /></td>
				    <td class="col_price"><fmt:formatNumber value="${total.goodsAmount}" pattern="#,##0" /></td>
				    <td class="col_price"><fmt:formatNumber value="${total.deliveryAmount}" pattern="#,##0" /></td>
				    <td class="col_total"><fmt:formatNumber value="${total.totalAmount}" pattern="#,##0" />원</td></tr>
			</tfoot>
		</table>
	</div>
</section>
<script src="${ctx}/js/sales.js?v=${assetV}" defer></script>
<%@ include file="../common/footer.jsp" %>
