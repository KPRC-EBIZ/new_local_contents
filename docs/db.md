# DB 연동 가이드

현재 MVP는 데이터베이스에 접속하지 않습니다. JPA, MyBatis, JdbcTemplate 의존성도 없습니다.

## 조회 구조

```text
JSP / 기존 화면 스크립트
  ↑
Controller
  ↓
Service
  ↓
DataProvider
  ↓
Empty*DataProvider   ← 현재, 빈 결과
DbDataProvider       ← 이후, SQL이 확정된 뒤 추가
```

화면 스크립트는 `window.__KPRC_FEED`를 읽습니다. 이 값은 `ScreenFeedService`가 공지·카드·가격 제공자에서 만듭니다. 기본 상태는 `NOT_CONNECTED`이고 목록은 비어 있습니다. `app-05.js`의 `ITEMS`, `NOTICES`, `CARDS`와 `app-06.js`의 `SAMPLE`, `CATALOG`는 이 피드의 배열을 가리킵니다. 예전 샘플 JSON과 제거 전 스크립트 사본은 `src/test/resources/fixtures`에만 있습니다.

가격 행을 넣을 때는 `values`에 지역별 시계열을 넣습니다. `base`와 `factor`만 있으면 `series()`가 화면에서 다시 계산합니다. `ITEMS`와 `SAMPLE`은 서로 다른 원천이므로 합치지 않습니다.

가격 0과 값 없음은 원본과 같이 구분합니다. 없는 월·지역 값은 채우지 않습니다.

## 연동 예정 위치

| 화면 | 현재 구현 | 이후 SQL을 둘 곳 |
|---|---|---|
| 홈 공지 | `EmptyNoticeDataProvider` | `NoticeDataProvider`의 DB 구현체. 결과는 `notices`로 피드에 들어갑니다. |
| 홈 카드뉴스 | `EmptyCardNewsDataProvider` | `CardNewsDataProvider`의 DB 구현체. 결과는 `cards`로 들어갑니다. |
| 주요자재 워크북 | `EmptyPriceDataProvider` | `PriceDataProvider`의 DB 구현체. 결과는 `sample`로 들어갑니다. |
| 지회 본문 표·이미지 | 지회 HTML의 해당 배열을 비움 | 같은 화면 키를 피드에 추가한 뒤 지회 스크립트가 그 배열을 읽게 연결 |

지회 소개, 연락처, 업무 절차는 HTML에 남아 있습니다. 시황, 입찰, 품목 등재 이미지, 우수업체, 지역산업 키워드의 샘플 행은 기본 실행에서 빼 두었습니다.

## 구현체 교체

1. 제공된 SQL과 접속 정보를 확인합니다. 접속 정보는 환경변수로 두고 저장소에 넣지 않습니다.
2. `DbNoticeDataProvider`처럼 같은 인터페이스의 `@Component`를 추가합니다.
3. SQL은 파라미터 바인딩만 사용합니다.
4. 조회 결과를 기존 DTO로 매핑합니다. `NoticeItem`, `CardNewsItem`, 가격은 화면이 쓰던 JSON 필드(`id`, `name`, `values`)를 유지합니다.
5. Mock 클래스의 `@Component`를 제거하거나 `@ConditionalOnProperty`로 전환합니다. 컨트롤러와 JSP는 바꾸지 않습니다.
6. 화면 스크립트의 `NOTICES`, `CARDS`, `SAMPLE`을 서버가 내려준 같은 값으로 바꾸는 작업은 SQL 결과가 원본 샘플과 같은 필드일 때 합니다. 값이 달라지면 화면 문구도 함께 검토합니다.
