# API 연동 가이드

현재는 외부 API를 호출하지 않습니다. 인증키는 브라우저로 내려가지 않습니다.

## 대상

| 키 | 화면 | 인터페이스 |
|---|---|---|
| `material-news` | 물가추이 프로그램의 관련 뉴스 원문 | `MaterialNewsClient` |
| `busan-events` | 부산경남 전시·관광 카드 | `BusanPlaceClient` |
| `busan-partners` | 부산경남 우수업체 카드 | `BusanPartnerClient` |
| `daejeon-news` | 대전충청 지역정보 재확인 | `DaejeonNewsClient` |
| `daejeon-topics` | 대전충청 분야별 지역정보 | `DaejeonTopicClient` |
| `daegu-bids` | 대구경북 입찰 목록 | `DaeguBidClient` |
| `gwangju-places` | 광주전라 장소·특산물 | `GwangjuPlaceClient` |

설정은 `application.yml`의 `kprc.api.*`입니다. URL, 키, 타임아웃은 환경변수로 바꿉니다. 비어 있어도 애플리케이션은 실행됩니다.

스텁은 `integration.api.StubApiClients`에 있고 `ApiResult.status`로 `NOT_CONNECTED`, `OK`, `EMPTY`, `FAILED`를 구분할 수 있습니다. 응답 필드는 확정하지 않았습니다.

## 임시 메시지

클릭 대상은 `static/js/api-placeholder.js`의 선택자입니다. 메시지 상자는 `views/common/api-placeholder-modal.jsp`와, 지회 문서에 삽입되는 `templates/api-placeholder-modal.html`입니다.

지회 HTML 안의 `/api/` 요청은 `BranchDocumentController`가 문서 앞에 넣는 스크립트가 거절합니다. 광주전라 나라장터 호출과 대전충청 `/api/region-content` 호출이 여기 해당하며, 이 둘은 임시 메시지 대상이 아닙니다. 원본의 대체 화면이 유지됩니다.

## 하나 제거할 때

1. 해당 API 클라이언트의 스텁을 실제 구현으로 바꿉니다.
2. `api-placeholder.js`의 `RULES`에서 그 키만 지웁니다.
3. 화면은 그대로 두고, 클릭 시 모달 대신 서버가 조회한 결과를 보여 주도록 연결합니다.

## 모두 제거한 뒤

1. `api-placeholder.js`와 두 모달 파일을 삭제합니다.
2. `shell.jsp`와 `BranchDocumentController`의 삽입 코드를 삭제합니다.
3. `/api/` 거절 스크립트도 삭제합니다.
4. 스텁 클래스를 삭제합니다. 인터페이스와 `ApiResult`는 실제 클라이언트에서 계속 씁니다.
