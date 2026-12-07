<%@ include file="../common/header.jsp" %>
<%-- 토스페이먼츠 테스트 결제 (카드 · 간편결제) — 수업 실습(pg/checkout.jsp)의 결제창 호출을 옮겨 왔다 --%>
<h2>결제</h2>
<ol class="order_steps">
	<li>장바구니</li>
	<li class="on">주문서</li>
	<li>주문완료</li>
</ol>
<table class="formtable">
	<tr><th>주문 상품</th><td><c:out value="${orderName}" /></td></tr>
	<tr><th>최종 결제 금액</th><td><fmt:formatNumber value="${amount}" pattern="#,##0" />원</td></tr>
</table>
<p class="field_help">토스페이먼츠 테스트 결제창이 열립니다. 카드 또는 간편결제를 고르세요. 테스트 결제라 실제 돈은 빠져나가지 않습니다.</p>
<p id="tossNotice" role="status"></p>
<div class="btnstyle">
	<button type="button" id="tossPay" class="btn btn_primary" data-key="${clientKey}" data-order="${tossOrderId}"
	        data-amount="${amount}" data-name="<c:out value='${orderName}' />">결제창 열기</button>
	<a class="btn btn_sub" href="${ctx}/order/form">주문서로</a>
</div>
<script src="https://js.tosspayments.com/v2/standard"></script>
<script>
(function () {
	var button = document.getElementById("tossPay");
	var back = location.origin + "${ctx}/order/toss/";
	/* 결제창 열기 — 인증이 끝나면 토스가 success / fail 주소로 돌려보낸다 */
	async function open() {
		button.disabled = true;
		try {
			var toss = TossPayments(button.dataset.key);
			var payment = toss.payment({ customerKey: TossPayments.ANONYMOUS });
			await payment.requestPayment({
				method: "CARD",
				amount: { currency: "KRW", value: Number(button.dataset.amount) },
				orderId: button.dataset.order,
				orderName: button.dataset.name,
				successUrl: back + "success",
				failUrl: back + "fail"
			});
		} catch (error) {
			document.getElementById("tossNotice").textContent = error.message || "결제창을 열 수 없습니다.";
		} finally {
			button.disabled = false;
		}
	}
	button.onclick = open;
	open();
})();
</script>
<%@ include file="../common/footer.jsp" %>
