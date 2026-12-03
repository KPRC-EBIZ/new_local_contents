# 목업 데이터 제거 보고

기준일 2026-12-02. 기본 실행은 빈 데이터를 쓰고, 예전 샘플은 테스트 자원에만 둡니다. 화면 골격, 경로, 제공자 인터페이스는 유지했습니다.

`docs/MOCK_DATA_INVENTORY.md`는 없습니다. 제거 전 목록은 [mock-data.md](mock-data.md)이고, 이 문서가 그 이후 상태입니다.

## 13-1. 목업 데이터 제거 현황

| 페이지 | 메뉴 | 세부 영역 | 기존 목업 데이터 | 기존 관리 위치 | 처리 방식 | 변경 후 상태 |
|---|---|---|---|---|---|---|
| 홈 | 로컬알림 | 공지 목록 | 공지 4건 | `notices.json`, `app-05.js` `NOTICES` | 테스트 환경으로 이동 | 빈 목록, `DB 연동 예정입니다.` |
| 홈 | 카드뉴스 | 포스터 | 카드 이미지와 제목 | `card-news.json`, `app-05.js` | 테스트 환경으로 이동 | 빈 트랙, 같은 안내 |
| 홈 | 주요자재가격 | 품목, 지역 가격, 추이 | 철근·레미콘·아스콘·철스크랩 시계열 | `sample-prices.json`, `app-06.js` `SAMPLE` | 테스트 환경으로 이동 | 그래프 없음, 같은 안내 |
| 주요자재가격 | 품목 표 | 품종, 품목, 월별 가격 | 워크북과 카탈로그 | `app-06.js` `CATALOG` | 빈 데이터 반환으로 변경 | 표 헤더와 안내만 |
| 물가추이 | 프로그램 | 가격추이, 월별 표 | 같은 워크북 | `app-06.js` | 빈 데이터 반환으로 변경 | 안내와 `관련 뉴스` 링크 |
| 물가추이 | 관련 뉴스 | 뉴스 카드 | 검증 링크 샘플 | `app-08.js` `MATERIAL_NEWS` | 제거 | 링크 하나. 클릭 시 API 안내 |
| 지역별 가격 | 주요자재·생활물가 | 지역 금액 | 계산된 시계열, `LIVING` | `app-05.js` | 빈 데이터 반환으로 변경 | 표 헤더와 안내 |
| 공지 | 목록·상세 | 제목과 본문 | 공지 4건 | `notices.json` | 테스트 환경으로 이동 | 검색·필터는 0건 |
| 입찰·시황·광고 | 목록 | 공고, 시황, 가상 업체 | `BIDS`, `MARKET`, `ADS` | `app-05.js` | 빈 데이터 반환으로 변경 | 영역은 유지, 행 없음 |
| 부산경남 | 시황·입찰 | 뉴스 행, 공고, 활동지수 | 샘플 행과 차트 배열 | `orig-busan.html` | 제거 | 안내 행. 차트 데이터 없음 |
| 부산경남 | 전시·관광, 우수업체 | API 카드 | 가상 행사·업체 | `orig-busan.html` | 제거 | 카드 한 장씩. 클릭 시 API 안내 |
| 부산경남 | 조사용역 실적, 산업 카드, 특산물 | 표와 이미지 | 원본 HTML의 행 | `orig-busan.html` | 확인 필요 | 그대로 유지 |
| 대전충청 | 가격 조회, AI 차트, 업체 광고 | 금액과 이미지 | 이형철근 예시, 대흥우드, 자료 이미지 | `orig-daejeon.html` | 제거 | 빈 배열. 조회 행 없음 |
| 대전충청 | 지역정보 | 경제뉴스, 분야 목록 | 샘플 프로필 | `orig-daejeon.html` | 제거 | `분야별 지역정보` 버튼. 클릭 시 API 안내 |
| 대전충청 | 지역 안내 문안 | 성심당, 전시장 | 원본 문장 | `REGION_GUIDES`, `details` | 확인 필요 | 그대로 유지 |
| 대구경북 | 구독·의뢰·키워드 | 비율, 업체, 키워드 | 60.8% 등, 신우기전 | `orig-daegu.html` | 제거 | 안내. 광고 이미지 없음 |
| 대구경북 | 입찰정보 | 공고 행 | 예시 공고 | `orig-daegu.html` | 제거 | `입찰공고` 한 행. 클릭 시 API 안내 |
| 광주전라 | 조사 분야, 이용 현황, 회원, 산업, 전시 | 통계와 목록 | 샘플 배열 | `orig-gwangju.html` | 제거 | 빈 목록과 안내 |
| 광주전라 | 전시·지역정보 | 장소·특산물 | 샘플 장소 | `orig-gwangju.html` | 제거 | `장소·특산물` 카드. 클릭 시 API 안내 |
| 공통 | 지회 소개 | 연락처, 절차, 지도, 로고 | 고정 문안 | 스크립트 `BR`, 지회 HTML | 정적 콘텐츠로 유지 | 변경 없음 |
| API | 스텁 | 뉴스·공고·업체 본문 | 없음 | `StubApiClients` | 빈 데이터 반환으로 변경 | 원래부터 `NOT_CONNECTED` |

처리하지 않은 중복 문장도 실행 파일에 남아 있습니다. `app-06.js`의 앞선 `renderTest`와 `priceBlock`은 나중에 같은 이름의 함수로 덮이므로, 카탈로그가 비어 있으면 실행되지 않습니다. 그 문자열에는 예전 설명(엑셀 360원, 370원)이 있습니다.

## 13-2. 변경 파일 목록

| 파일 경로 | 관련 클래스·메서드 | 변경 내용 | 변경 이유 |
|---|---|---|---|
| `notice/provider/EmptyNoticeDataProvider.java` | `findAll` | 빈 목록. `@Component` | 기본 실행에서 공지 샘플 제거 |
| `cardnews/provider/EmptyCardNewsDataProvider.java` | `findAll` | 빈 목록 | 카드 샘플 제거 |
| `price/provider/EmptyPriceDataProvider.java` | `workbook` | 빈 배열 | 가격 샘플 제거 |
| `common/feed/ScreenFeedService.java` | `json` | 상태와 빈 목록을 JSON으로 출력 | 화면이 한 피드만 읽게 |
| `MockNoticeDataProvider.java` 등 3개 | — | `src/main`에서 삭제 | 실행 시 빈 구현과 겹치지 않게 |
| `src/main/resources/fixtures/*.json` | — | 삭제 | WAR에 샘플이 들어가지 않게 |
| `src/test/resources/fixtures/` | `ArchivedFixtureReader` | JSON, 제거 전 JS, 지회 HTML | 테스트에서만 사용 |
| `ShellController.java` | 화면 모델 | `screenFeedJson` 추가 | JSP가 피드를 받게 |
| `shell.jsp` | — | `__KPRC_FEED`와 `data-source.js` | 공통 빈 상태 |
| `application.yml` | `kprc.data.status` | 기본 `NOT_CONNECTED` | 이후 상태 구분 |
| `static/js/data-source.js` | `kprcDbMessage` | 미연동·정상·없음·실패 문구 | 문구를 한곳에서 |
| `static/js/app-05.js` | `ITEMS`, `series`, `latest` | 피드 참조, 없는 품목은 빈 시계열 | 하드코딩 가격 제거 |
| `static/js/app-06.js` | `renderPrices`, `renderTest`, `priceBlock`, `bindPrice` | 빈 카탈로그면 안내만 | 없는 행의 `[5]` 접근 방지 |
| `static/js/app-08.js` | `renderTest` | 빈 `SAMPLE`이면 이전 함수 | 뉴스 섹션의 undefined 방지 |
| `static/js/app-12.js` | `m_render*`, `m_bind*` | 품목 없으면 안내 후 반환 | 모바일 빈 화면 |
| `static/js/route-bridge.js` | `kprcCurrentRoute` | 앱 경로가 아닌 해시는 무시 | `#u-news`가 홈으로 되돌리지 않게 |
| `branch/orig-*.html` | 지회 스크립트 | DB·API 샘플 배열만 비움 | 소개·연락처는 유지 |
| `LocalContentApplicationTests.java` | 조회 테스트 | 빈 결과와 보관 샘플을 분리 검증 | 실행 데이터와 테스트 데이터 |

## 13-3. 향후 실제 데이터 연동 가이드

| 연동 구분 | 대상 화면 | 현재 상태 | 추후 수정할 파일 | 실제 연동 방법 |
|---|---|---|---|---|
| DB | 공지 | `NOT_CONNECTED`, 빈 목록 | `EmptyNoticeDataProvider`를 구현체 하나로 교체 | SQL 결과를 `Notice` 목록으로. 피드는 `notices` |
| DB | 카드뉴스 | 빈 목록 | `EmptyCardNewsDataProvider` 교체 | `cards`와 포스터가 필요하면 `posterCards` |
| DB | 주요자재·지역 가격 | `sample`, `catalog` 빈 배열 | `EmptyPriceDataProvider` 교체 | 워크북 JSON과 같은 모양. 지역 값은 `values` |
| DB | 홈 자재 `ITEMS` | 빈 배열 | `ScreenFeedService`의 `items` | 품목 배열. `base`만 넣으면 화면이 값을 다시 계산함 |
| DB | 지회 표·이미지 | HTML 배열이 비어 있음 | 각 `orig-*.html`의 배열을 피드 키로 교체 | SQL 결과를 그 키에 넣고 스크립트는 유지 |
| API | 관련 뉴스, 지회 뉴스·업체·공고·장소 | 스텁 `NOT_CONNECTED` | `StubApiClients`를 실클라이언트 구현으로 교체 | 응답이 생기면 `api-placeholder.js`의 해당 `key` 규칙을 삭제 |

상태 값은 `kprc.data.status`입니다. `NOT_CONNECTED`는 `DB 연동 예정입니다.`, `OK`와 `EMPTY`는 `등록된 자료가 없습니다.`, `FAILED`는 `자료를 불러오지 못했습니다.`

API 안내 창은 `api-placeholder.js`와 `api-placeholder-modal.jsp`입니다. 실연동 후 해당 선택자만 규칙에서 빼면 클릭이 안내 창을 열지 않습니다. 지회 문서에 넣은 같은 스크립트도 함께 빼면 됩니다.

## 13-4. 검증 결과

- 빌드: Java 17.0.12, `.\mvnw.cmd test` 3건 성공. 그 앞의 `package`로 `target/local-content.war` 생성. Spring Boot 4.1.3, Tomcat 11.0.27.
- 실행: `java -jar target/local-content.war`가 포트 8080에서 기동. 기동 로그에 `ERROR`와 `Exception` 없음.
- 화면: 너비 412px에서 홈, 주요자재가격, 물가추이, 지역별 가격, 생활물가, 공지, 입찰, 시황, 광고를 열었고 예외 없이 `DB 연동 예정입니다.`가 보였습니다. 본문에 `원` 금액과 `NaN`은 없었습니다.
- 지회: 네 문서가 iframe에서 열렸습니다. 부산 `전시·관광 안내`, 대전 `분야별 지역정보`, 대구 `입찰공고`, 광주 `장소·특산물` 클릭 시 `현재 API 연동 전입니다.`가 열리고 확인 후 닫혔습니다.
- API: 물가추이 `관련 뉴스`도 같은 창이 한 번 열렸습니다. 페이지를 열기만 해서 창이 뜨지는 않았습니다.
- WAR: 정리 후 패키지에서 `fixtures`, `notices.json`, `sample-prices.json` 항목 0건. `app-05.js`에 `해송` 없음. `app-06.js`에 `800000` 없음.
- 정적 콘텐츠: 네 지회 주소와 전화가 홈에 남아 있습니다.

### 미검증

- PC 너비. 이번 브라우저 확인은 412px만 했습니다.
- 지회 하위 메뉴를 하나씩 누른 화면.
- CSV 다운로드. 가격 행이 없어 버튼을 누르지 않았습니다.
- 브라우저 개발자도구 콘솔 전체. 호출한 경로에서는 예외가 반환되지 않았습니다.
- 대전·광주 본문 텍스트에는 `DB 연동 예정입니다.`가 보이지 않았습니다. HTML 원문에는 있습니다. 접힌 구역일 수 있어 화면에서 다시 확인이 필요합니다.
- 실행 중 WAR를 다시 풀어 테스트 자원 부재를 재확인하지는 않았습니다. 확인한 패키지는 같은 소스의 직전 빌드입니다.

### 추가 확인

- 대전충청 `REGION_GUIDES`와 `details`의 성심당·전시장 문장.
- 부산경남 조사용역 실적 표, 산업 카드, 특산물.
- `app-06.js`에 남아 있는, 실행되지 않는 예전 가격 설명.
- `MockBranchSampleProvider`는 구역 이름만 있고 컨트롤러가 쓰지 않습니다.
- 광주 `loadBids()`는 문서 로드 시 `/api/bids`를 호출하고, 지회 스크립트가 그 호출을 거절합니다. 콘솔 안내가 남을 수 있습니다.
