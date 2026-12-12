<%--
  관리자 콘솔 틀 — 왼쪽 메뉴 + 오른쪽 본문.
  여기서 연 admin_layout · admin_main 은 footer.jsp 가 adminLayout 을 보고 닫는다.
  지금 화면 표시(on)는 ui.js 가 한다.
--%>
<c:set var="adminLayout" value="${true}" />
<div class="admin_layout">
<nav class="admin_side" aria-label="관리자 메뉴">
  <p class="admin_side_title">관리자 콘솔</p>
  <p class="admin_side_group">운영</p>
  <ul class="admin_nav">
    <li><a href="${ctx}/admin/dashboard">대시보드</a></li>
    <li><a href="${ctx}/admin/sales">매출 분석</a></li>
    <li><a href="${ctx}/admin/product-sales">상품별 매출</a></li>
  </ul>
  <p class="admin_side_group">상품</p>
  <ul class="admin_nav">
    <li><a href="${ctx}/admin/products">상품</a></li>
    <li><a href="${ctx}/admin/conflicts">금지 조합</a></li>
    <li><a href="${ctx}/admin/categories">카테고리</a></li>
  </ul>
  <p class="admin_side_group">주문 · 고객</p>
  <ul class="admin_nav">
    <li><a href="${ctx}/admin/orders">주문·배송</a></li>
    <li><a href="${ctx}/admin/members">회원</a></li>
    <li><a href="${ctx}/admin/qna">문의답변</a></li>
    <li><a href="${ctx}/admin/reviews">리뷰</a></li>
  </ul>
  <p class="admin_side_group">콘텐츠</p>
  <ul class="admin_nav">
    <li><a href="${ctx}/admin/notices">공지</a></li>
  </ul>
</nav>
<div class="admin_main">
