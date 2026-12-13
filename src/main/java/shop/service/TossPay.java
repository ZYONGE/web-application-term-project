package shop.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/*
  토스페이먼츠 테스트 결제 (API 개별 연동 키) — 결제 승인 · 취소 API 호출.
  수업 실습 코드(pg.PaymentServlet)의 승인 부분을 옮겨 왔다.

  키는 소스에 적지 않고 context.xml 의 <Environment> 에서 읽는다 (context.xml 은 git 에 안 올라간다).
    toss/clientKey  test_ck_...
    toss/secretKey  test_sk_...
  테스트 키가 없으면 ready() 가 false — 주문서는 예전처럼 바로 결제완료로 처리한다.
*/
final class TossPay {

	private static final String API = "https://api.tosspayments.com/v1/payments/";
	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
	static final String CLIENT_KEY = lookup("toss/clientKey");
	private static final String SECRET_KEY = lookup("toss/secretKey");

	private TossPay() {
	}

	/* context.xml 의 설정값 (없으면 null) */
	private static String lookup(String name) {
		try {
			return (String) new InitialContext().lookup("java:comp/env/" + name);
		} catch (NamingException e) {
			return null;
		}
	}

	/* 테스트 키가 둘 다 있을 때만 토스 결제창을 쓴다 (라이브 키는 받지 않는다) */
	static boolean ready() {
		return CLIENT_KEY != null && CLIENT_KEY.startsWith("test_ck_")
				&& SECRET_KEY != null && SECRET_KEY.startsWith("test_sk_");
	}

	/* 결제 승인 — 토스가 "DONE" 이고 주문번호 · 금액이 같으면 실제 결제 수단("카드" · "간편결제"), 아니면 null */
	static String confirm(String paymentKey, String orderId, int amount) {
		JsonObject body = new JsonObject();
		body.addProperty("paymentKey", paymentKey);
		body.addProperty("orderId", orderId);
		body.addProperty("amount", amount);
		JsonObject p = call("confirm", body, orderId);
		boolean ok = p != null && "DONE".equals(text(p, "status")) && orderId.equals(text(p, "orderId"))
				&& String.valueOf(amount).equals(text(p, "totalAmount"));
		return ok ? text(p, "method") : null;
	}

	/* 결제 취소 — 주문 저장 실패 · 주문 취소 때 돈을 돌려준다. 토스가 받아 주면 true */
	static boolean cancel(String paymentKey, String reason) {
		JsonObject body = new JsonObject();
		body.addProperty("cancelReason", reason.length() <= 200 ? reason : reason.substring(0, 200));
		return call(paymentKey + "/cancel", body, "cancel-" + paymentKey) != null;
	}

	/* 토스 API 호출 — 200 이면 응답 JSON, 아니면 null (오류 내용은 서버 로그로) */
	private static JsonObject call(String path, JsonObject body, String idempotencyKey) {
		String auth = Base64.getEncoder().encodeToString((SECRET_KEY + ":").getBytes(StandardCharsets.UTF_8));
		HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(API + path))
				.timeout(Duration.ofSeconds(15))
				.header("Authorization", "Basic " + auth)
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body.toString()));
		if (idempotencyKey != null) {
			req.header("Idempotency-Key", idempotencyKey);
		}
		try {
			HttpResponse<String> res = CLIENT.send(req.build(), HttpResponse.BodyHandlers.ofString());
			if (res.statusCode() != 200) {
				System.err.println("[TossPay] " + path + " " + res.statusCode() + " " + res.body());
				return null;
			}
			return JsonParser.parseString(res.body()).getAsJsonObject();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (IOException | JsonParseException | IllegalStateException e) {
			System.err.println("[TossPay] " + path + " " + e);
		}
		return null;
	}

	/* JSON 값을 문자열로 (없으면 null) */
	private static String text(JsonObject p, String name) {
		return p.has(name) && !p.get(name).isJsonNull() ? p.get(name).getAsString() : null;
	}
}
