# AI AGENT 결정이력 기록
<!-- Maintainer: 김지용 (GitHub: ZYONGE) -->

`DECISIONS LOG` 섹션에 소스코드의 변경, 추가, 삭제, 생성 사항에 대한 결정 이력을 기록한다.

- commit 메시지와 동일한 내용으로 기록한다.
- AGENT 모델이 아닌 **실제 작업자 이름**으로 기록한다.
- 각 commit을 1행(1단위)으로 기록하며, 날짜·작업자·변경파일·변경사항을 표에 적는다.
- 새 기록은 표의 **맨 아래**에 한 행씩 추가한다.
- 변경파일이 여러 개이면 `<br>`로 구분하고, 셀 안의 `|` 문자는 `\|`로 적는다.

## 작성 예시

```
| 11-24 | 김지용 | `DECISIONS.md` | 수정: 결정 이력 문서 형식 정리, 표 프레임 구성 |
```

# DECISIONS LOG

| 날짜(MM-DD) | 작업자 | 변경파일 | 변경사항 |
|:---:|:---:|---|---|
| 10-27 | 김지용 | `.gitignore`<br>`LICENSE`<br>`README.md` | First commit |
| 10-27 | 김지용 | 총 20개 — `.settings/` (7)<br>`WebContents/WEB-INF/lib/` (6)<br>루트 파일 (4)<br>`WebContents/META-INF/` (1)<br>`WebContents/WEB-INF/` (1)<br>`src/main/java/` (1) | Add Dynamic Web Project and update README |
| 10-27 | 김지용 | `README.md` | Update in 1027 |
| 10-27 | 김지용 | 총 36개 — `WebContents/css/pages/` (7)<br>`WebContents/css/components/` (6)<br>`WebContents/css/base/` (3)<br>`docs/` (2)<br>`sql/` (2)<br>루트 파일 (1)<br>외 15개 폴더 (15) | Add project base structure |
| 10-28 | 김지용 | 총 8개 — `docs/tracks/` (4)<br>루트 파일 (1)<br>`WebContents/META-INF/` (1)<br>`WebContents/mockup/` (1)<br>`docs/` (1) | Add project charter and per-track handoff docs |
| 10-28 | 김지용 | 총 10개 — `docs/tracks/` (4)<br>`docs/` (2)<br>루트 파일 (1)<br>`WebContents/css/` (1)<br>`sql/` (1)<br>`src/main/java/shop/` (1) | Add per-directory session guides and main-only branch policy |
| 10-29 | 김지용 | `CLAUDE.md`<br>`docs/STATUS.md` | Allow zyonge_Sandbox as the single branch exception |
| 10-29 | 김지용 | `CLAUDE.md` | Point sandbox experiments at a separate checkout folder |
| 10-30 | 김지용 | `CLAUDE.md`<br>`docs/CLAUDE.md`<br>`docs/STATUS.md`<br>`sql/CLAUDE.md`<br>`src/main/java/shop/CLAUDE.md` | Compress project charter and session guides to current state |
| 10-30 | 김지용 | `WebContents/css/DECISIONS.md`<br>`docs/tracks/UI.md` | Compress UI decision log and track doc |
| 10-30 | 김지용 | `docs/tracks/JSP.md` | Compress JSP track doc |
| 10-30 | 김지용 | `docs/tracks/ERD.md` | Compress ERD track doc |
| 10-30 | 김지용 | `docs/tracks/SCHEMA.md` | Compress DB schema track doc |
| 11-02 | 김지용 | `CLAUDE.md` | Record zyonge_LLMIntegration branch and its LLM API exception |
| 11-03 | 김지용 | `CLAUDE.md` | Rename branches to sandbox and LLM_integration |
| 11-03 | 김지용 | `docs/tracks/ERD.md` | Update branch name in ERD track doc |
| 11-23 | 김지용 | 총 135개 — `src/main/java/shop/service/` (13)<br>`src/main/java/shop/model/` (12)<br>`WebContents/common/` (11)<br>`WebContents/admin/` (10)<br>`WebContents/mockup/` (10)<br>`src/main/java/shop/dao/` (10)<br>외 21개 폴더 (69) | Copy sandbox source into main |
| 11-23 | 김지용 | 총 164개 — `WebContents/images/detail/` (81)<br>`WebContents/images/product/` (42)<br>`src/main/java/shop/llm/` (9)<br>`sql/` (7)<br>`WebContents/js/` (4)<br>`src/main/java/shop/service/` (3)<br>외 13개 폴더 (18) | Copy sandbox working tree into main |
| 11-23 | 김지용 | `CLAUDE.md` | Drop LLM_integration branch from CLAUDE.md |
| 11-24 | 김지용 | `DECISIONS.md` | 수정: 결정 이력 문서 형식 정리, 표 프레임 구성 |
| 11-24 | 김지용 | `AGENTS.md` | 추가: AI AGENT 작업규칙 명세 (Git 작업 규칙 · 소스코드 작성 규칙) |
| 11-24 | 김지용 | `WebContents/images/product/*.png` (49)<br>`sql/data.sql` | 수정: 시드 상품 이미지를 images/product 로 이동하고 트랙 대표 이미지 지정, upload/ 는 관리자 업로드 전용 |
| 11-24 | 김지용 | `DECISIONS.md` | 추가: main 브랜치의 이전 커밋 이력 19건을 결정 이력 표에 기록 |
| 11-24 | 김지용 | `WebContents/dev/*.jsp` (삭제 7)<br>`WebContents/common/devnav.jsp` (삭제)<br>`src/main/java/shop/service/DevServlet.java` · `Erd.java` · `erd.mmd` (삭제)<br>`src/main/java/shop/dao/` (6) · `model/Member.java` · `service/` (4)<br>`WebContents/common/header.jsp` · `member/login.jsp` · `admin/` (2) · `css/` (2) · `mockup/` (2)<br>`sql/schema.sql` · `sql/data.sql` · `sql/llm_test_data.sql` | 삭제: DEV(개발자) 역할과 /dev 도구 전부 제거 — 사용자는 USER · ADMIN 만, admin_log.mode · delivery_history.is_forced 컬럼 제거 |
| 11-24 | 김지용 | `CLAUDE.md`<br>`WebContents/META-INF/context.xml.example`<br>`WebContents/mockup/_layout.html`<br>`sql/data.sql` | 수정: sandbox 브랜치 삭제에 맞춰 프로젝트 설정을 main 기준으로 통일 (브랜치 규약 · DB 템플릿 · 목업 푸터 · 시드 주석) |
| 11-24 | 김지용 | `README.md` | 수정: README.md 전 항목을 최신 코드 기준으로 작성 (아키텍처 · ERD 22테이블 · 기능 · 핵심 구현 · URL · UI · 구조 · 실행) |
| 11-24 | 김지용 | `src/main/java/shop/dao/` (8) — `AdminDAO` · `BoardDAO` · `CategoryDAO` · `ConfigDAO` · `ConflictDAO` · `DB` · `OrderDAO` · `ProductDAO` | refactor(dao): simplify — 중첩 삼항을 if 문으로, 반복 계산 제거, generated-keys ResultSet 닫기 |
| 11-24 | 김지용 | `src/main/java/shop/service/` (9) — `AdminProductServlet` · `AdminServlet` · `BaseServlet` · `CartServlet` · `CustomServlet` · `MemberServlet` · `MypageServlet` · `OrderServlet` · `ProductServlet` | refactor(service): simplify — 역할 확인 · 숫자 목록 파싱 헬퍼로 중복 제거, 반복 조회를 지역 변수로, 관리자 QnA 답변 · 리뷰 삭제를 메서드로 분리 |
| 11-24 | 김지용 | `src/main/java/shop/llm/LlmCache.java`<br>`src/main/java/shop/llm/LlmService.java`<br>`src/main/java/shop/llm/LlmWorker.java` | refactor(llm): simplify — 요약 최신 여부 검사를 isCurrent 하나로, 같은 catch 두 개를 합침, 로그 메서드 조기 return |
| 11-24 | 김지용 | `src/main/java/shop/model/Item.java`<br>`src/main/java/shop/model/Order.java`<br>`src/main/java/shop/model/Product.java` | refactor(model): simplify — Item 판매중 검사를 isSelling 하나로, Order 상품 요약 중복 null 검사 정리, Product 주석 위치 바로잡기 |
| 11-24 | 김지용 | `WebContents/admin/orders.jsp`<br>`WebContents/custom/index.jsp`<br>`WebContents/mypage/index.jsp`<br>`WebContents/product/view.jsp` | refactor(jsp): simplify — 반대 조건 c:if 쌍을 c:choose 로, custom 화면은 header 의 me 를 사용, 들여쓰기 정리 |
| 11-24 | 김지용 | `WebContents/css/components/card.css` · `warnbox.css`<br>`WebContents/css/pages/cart.css` · `custom.css` · `main.css` · `order.css` · `product.css` | refactor(css): simplify — 같은 선택자로 여러 번 덮어쓰던 규칙 합치기, 늘 덮여 적용되지 않던 선언 제거 |
| 11-24 | 김지용 | `WebContents/js/banner.js`<br>`WebContents/js/custom.js` | refactor(js): simplify — custom.js 반복 계산 · URL 문자열 한 번으로, banner.js 중첩 삼항과 중복 ready 검사 정리 |
| 11-24 | 김지용 | `DECISIONS.md` | 추가: 단순화 커밋 7건(dao · service · llm · model · jsp · css · js)을 결정 이력 표에 기록 |
| 11-24 | 김지용 | `docs/study/` (12) — `00-overview` · `01-architecture` · `02-db` · `10-기능-*` (6) · `20-simplify` · `30-qna` · `40-script` | 추가: 발표 준비 학습 노트 12개 (개요 · 구조 · DB · 기능별 흐름 · 단순화 · 예상 질문 · 발표 대본) |
| 11-30 | 윤하원 | `WebContents/images/product/*.png` (38) | 수정: 낱개 상품 대표 이미지를 실제 제품 사진으로 복원 |
| 12-01 | minjun2388 | `WebContents/upload/sample-track-*.png` (11) | 디자인: 필살기 팩 11종 약국식 실사 패키지 이미지 — 필살기 브랜딩·팩별 SD 캐릭터 |
| 12-01 | 김지용 | `DECISIONS.md` | 추가: 다른 작업자(윤하원 · minjun2388)의 커밋 2건을 결정 이력 표에 기록 |
| 12-01 | 김지용 | `WebContents/images/product/track-*.png` (11)<br>`WebContents/upload/sample-track-*.png` (삭제 11) | 수정: 트랙 대표 이미지를 upload/ 의 새 패키지 이미지로 교체하고 기존 이미지 폐기 |
| 12-01 | 김지용 | `WebContents/main/index.jsp`<br>`WebContents/css/pages/main.css`<br>`sql/data.sql` | 수정: 메인 배너 7개 슬라이드 문구·링크 교체(공대생팩·히키코모리팩·원포올·추첨 이벤트 3종), 배너 이미지·캡슐 장식·라벨 제거, 추첨 이벤트 공지 3건(5~7) 시드 추가 |
| 12-01 | 김지용 | `WebContents/main/index.jsp`<br>`WebContents/css/pages/main.css` | 디자인: 메인 배너 슬라이드마다 글자 위치를 다르게(왼쪽 아래 · 가운데 · 위 · 오른쪽) — main_banner_top · main_banner_right 추가 |
| 12-01 | 김지용 | `WebContents/main/index.jsp`<br>`WebContents/css/pages/main.css` | 디자인: 메인 배너 모든 슬라이드 글자를 카드 한가운데로 정렬 — 위치 클래스(main_banner_center · top · right) 제거 |
| 12-01 | 김지용 | `WebContents/main/index.jsp` | 디자인: 메인 배너 3~7번 슬라이드의 둘째 줄 문구를 작은 글씨(main_banner_sub)로 변경 |
| 12-01 | 김지용 | `WebContents/css/pages/main.css` | 디자인: 메인 배너 글자 위치를 카드 한가운데에서 아래쪽 가운데로 변경 |
| 12-01 | 김지용 | `WebContents/main/index.jsp`<br>`WebContents/css/pages/main.css` | 디자인: 메인 배너 정리 — 글자 왼쪽 아래 정렬로 통일, 공대생팩을 첫 슬라이드로 옮겨 제목만 하단 정중앙·31px로 표시(main_banner_center), 맞춤 조합 제목을 "내가 원하는 영양소만"으로 축약, 크리스마스 카드 빨강 배경(main_banner_xmas), 추첨 이벤트 작은 문구 확대(main_banner_event) |
| 12-01 | 김지용 | `.gitignore` | 추가: .gitignore 에 devcheck 진단 기록 폴더(.devcheck/) 제외 |
| 12-01 | 김지용 | `WebContents/js/banner.js`<br>`WebContents/css/pages/main.css` | 개선: 메인 배너 devcheck 반영 — 끌기 후 Enter 클릭 무시·pointercancel 수정, 카운터를 멈춤 자리 기준(01 | 05)으로, 카드별 낭독기 위치 라벨·aria-live 추가, 안 쓰는 CSS·낡은 주석 정리 |
| 12-01 | 김지용 | `CLAUDE.md`<br>`docs/CLAUDE.md`<br>`docs/CRUD.md`<br>`docs/ERD.md`<br>`docs/STATUS.md`<br>`docs/tracks/` (삭제 4) | 삭제: 사용하지 않는 에이전트 안내·트랙 문서 9개 (CLAUDE.md · docs/CLAUDE.md · docs/CRUD.md · docs/ERD.md · docs/STATUS.md · docs/tracks/*.md) |
| 12-03 | 김지용 | `src/main/java/shop/service/BaseServlet.java`<br>`WebContents/common/header.jsp`<br>`WebContents/admin/notices.jsp` | 개선: 관리자 로그인 시 관리자 콘솔만 보이게 — 고객 화면(메인·상품·조합 맞추기·공지 등) 접근은 콘솔 첫 화면으로 보내고, 머리글의 고객 메뉴·검색 숨김, 로고는 콘솔로, 공지 관리 제목 링크는 수정 팝업으로 (김지용) |
| 12-03 | 김지용 | `WebContents/common/adminnav.jsp`<br>`WebContents/common/footer.jsp`<br>`WebContents/css/base/variables.css`<br>`WebContents/css/pages/admin.css`<br>`WebContents/admin/` (9)<br>`src/main/java/shop/service/AdminProductServlet.java` | 디자인: 관리자 콘솔 데이터 표시 표준화 — 왼쪽 그룹 메뉴(운영·상품·주문/고객·콘텐츠) 틀, 대시보드 지표 카드·배송 단계 흐름·7일 매출 합계·재고 부족 카드, 목록 표의 상태 배지(색=상태 종류)·숫자 오른쪽 정렬·번호 열·긴 글 두 줄 자르기·검색 건수 표시, 상태 배지 색 토큰 추가 |
| 12-03 | 김지용 | `src/main/java/shop/dao/AdminDAO.java`<br>`src/main/java/shop/service/AdminServlet.java`<br>`WebContents/admin/sales.jsp`<br>`WebContents/js/sales.js`<br>`WebContents/css/pages/admin.css`<br>`WebContents/common/adminnav.jsp`<br>`WebContents/admin/dashboard.jsp` | 추가: 관리자 매출 분석 탭 — 기간 선택(7·30·90일·이번 달·지난 달·전체·직접 선택)별 총 매출·주문 수·평균 주문 금액·상품금액/배송비, 직전 같은 기간 대비 증감, 일별 매출 추이 그래프(마우스·키보드 값 확인)와 일별 표. DB 변경 없이 기존 v_sales_daily 뷰를 읽기만 함 |
| 12-07 | 윤하원 | `src/main/java/shop/service/TossPay.java`<br>`src/main/java/shop/service/OrderServlet.java`<br>`WebContents/order/toss.jsp`<br>`WebContents/order/form.jsp`<br>`WebContents/META-INF/context.xml.example`<br>`src/main/java/shop/service/CartServlet.java`<br>`src/main/java/shop/dao/CartDAO.java`<br>`src/main/java/shop/service/BaseServlet.java`<br>`WebContents/common/header.jsp` | 추가: 토스페이먼츠 테스트 결제(수업 Payment Gateway 실습, API 개별 연동 키) — 주문서 결제 수단을 하나로 합쳐 토스 결제창에서 카드·간편결제 선택, 승인 API 확인 후 주문 저장(저장 실패 시 결제 취소), 실제 결제 수단 저장, 무통장 제거, 키는 context.xml(toss/clientKey·secretKey)에서 읽고 없으면 기존처럼 바로 결제완료. 개선: 장바구니 담기 결과를 alert 로 표시, 같은 상품을 다시 담으면 일수를 더함(최대 일수·재고 안에서) |
| 12-12 | 윤하원 | `src/main/java/shop/dao/AdminDAO.java`<br>`src/main/java/shop/service/AdminServlet.java`<br>`WebContents/admin/product_sales.jsp`<br>`WebContents/common/adminnav.jsp`<br>`WebContents/css/pages/admin.css` | 추가: 관리자 상품별 매출 탭(/admin/product-sales) — 매출 분석과 같은 기간 선택으로 상품별 주문 건수·판매 포 수·매출(단가×포 수)·매출 비중 막대·현재 재고·재고 소진 예상 일수·재고 상태(정상·재고부족·품절)를 보여주고 매출순·판매량순·재고 적은 순 정렬, 위에 상품 매출 합계·판매 수량·팔린 상품 수·재고 주의 지표 카드. DB 변경 없이 order_item · orders · product 를 읽기만 함 |
| 12-13 | 김지용 | `sql/schema.sql`<br>`src/main/java/shop/dao/OrderDAO.java`<br>`src/main/java/shop/service/OrderServlet.java`<br>`src/main/java/shop/service/TossPay.java` | 수정: 토스 결제 거래를 DB와 맞춤 — payment 에 토스 결제키(payment_key) 열 추가·저장, 주문 취소(회원·관리자) 때 토스 결제 취소 API 도 호출하고 토스가 거절하면 주문 취소 전체를 되돌림. 기존 DB는 ALTER TABLE payment ADD COLUMN payment_key VARCHAR(200) NULL AFTER method 실행 필요 |
| 12-16 | 김지용 | `WebContents/mockup/` (삭제 11)<br>`docs/study/` (삭제 12)<br>`WebContents/images/detail/oneforall-1.png` · `oneforall-2.png` (삭제)<br>`WebContents/images/banner_hero.png` (삭제)<br>`WebContents/css/pages/main.css`<br>`README.md`<br>`DECISIONS.md` | 삭제: 추출 전 미사용 파일 정리 — UI 목업(WebContents/mockup/ 11개), 쓰지 않는 상세 이미지(oneforall-1·2.png), 목업 전용 배너(banner_hero.png)와 main.css 의 main_custom 규칙, 발표 학습 노트(docs/study/ 12개) 제거, README 의 목업·docs 항목 삭제와 상세 이미지 수(101) 갱신 |
| 12-16 | 김지용 | `sql/schema.sql`<br>`sql/data.sql`<br>`DECISIONS.md` | 수정: SQL 주석에서 삭제된 문서(docs/ERD.md · docs/CONCEPT.md · CLAUDE.md) 참조 제거 — ERD § 절 번호 표기 삭제, schema.sql 머리 주석을 테이블 22 · 뷰 5 구성으로, payment 주석을 토스 테스트 결제 · payment_key 설명으로 갱신 (SQL 문은 그대로) |
| 12-16 | 김지용 | `WebContents/css/` (19)<br>`WebContents/js/custom.js` · `prodtabs.js` · `validate.js`<br>`DECISIONS.md` | 수정: CSS · JS 주석에서 삭제된 문서(DECISIONS D-09 · IMPACT · CRUD.md · STATUS · CLAUDE.md · ERD) 참조와 "JSP 배선 트랙 소유" 표기 제거, notice.css 의 낡은 접두어 표 경고 삭제, table.css 의 qna_answer 위치 설명 갱신 (스타일 · 동작은 그대로) |
| 12-16 | 김지용 | `README.md`<br>`DECISIONS.md` | 수정: README 를 최신 코드 기준으로 정리 — 토스 테스트 결제(개요 · 기능 · 결제 흐름 절 추가 · payment_key · 기존 DB ALTER 안내 · context.xml 토스 키), 관리자 콘솔 전용 접근 · 매출 분석 · 상품별 매출, 장바구니 다시 담기 일수 더하기, URL 표에 /admin/sales · /admin/product-sales · /order/toss/*, 개수 갱신(JSP 42 · JS 8 · 관리자 화면 11 · CHECK 10), 삭제된 CLAUDE.md 항목 제거 |
