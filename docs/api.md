# API 연동 가이드

인증키는 브라우저로 내려가지 않습니다. 대전충청은 **나라장터·TourAPI만** 서버에서 호출합니다(게시판 크롤링 없음).

## 대전충청 (구현됨)

| 자료 | 출처 | 스냅샷 | 클라이언트 |
|---|---|---|---|
| 입찰 | 조달청 나라장터 입찰공고정보서비스 | `data/daejeon/bids.json` | `SnapshotDaejeonBidClient` |
| 관광·축제 | 한국관광공사 KorService2 | `data/daejeon/tour.json` | `SnapshotDaejeonTopicClient` |

### 설정

| 키 | 설명 |
|---|---|
| `DATA_GO_KR_KEY` / `kprc.daejeon.collect.service-key` | 공공데이터포털 Decoding 인증키 |
| `kprc.snapshot.dir` | 스냅샷 루트 (기본 `data`) |
| `kprc.daejeon.collect.enabled` | 스케줄·수동 수집 on/off |
| `kprc.daejeon.collect.cron` | TourAPI 수집. 기본 `0 30 6,13 * * *` (KST, 1일 2회) |
| `kprc.daejeon.collect.run-on-startup` | 기동 시 Tour 1회 수집 |
| `kprc.collect.{지회}.cron` | 입찰 수집. 요구사항 1일 2회(06:30·13:30). 대전 06:30 / 부산 06:35 / 대구 06:40 / 광주 06:45 (오후 동일) |
| 광주 마감 저장 | 광주만 최근 7일 **진행중·마감**을 스냅샷에 남김. 화면에서 「진행 중 공고」/「최근 공고」로 나눔. 타 지회는 진행중만 |

키가 없으면 수집은 건너뛰고 **기존 스냅샷만** 읽습니다. 수동 수집: `POST /internal/daejeon/collect` (헤더 `X-KPRC-Internal-Token: <kprc.internal.token>` 필수. 환경변수 `KPRC_INTERNAL_TOKEN`).

보드 push(`POST /api/local-notices`, `/api/local-cards`, `/api/local-market`, `/api/local-analysis`, `/api/local-news`)도 같은 토큰이 필요합니다. 시황·AI 분석·관련 뉴스는 `{branch, itemId, title, html}` 배열로 받습니다. 홈페이지는 제목이 아니라 지회 코드와 품목 식별자로 카드를 고릅니다. 시황 카드는 받은 HTML을 sandbox iframe으로 보여 주고, iframe 높이는 카드 본문에 맞춥니다.

지회 문서(`/branch-documents/daejeon`) 응답에 `#kprc-bids`와 `window.__KPRC_DAEJEON_TOUR__`를 주입합니다. 메인 입찰(`app-17.js`)은 `#kprc-bids`를 읽습니다.

엔드포인트 기본값:

- 나라장터: `https://apis.data.go.kr/1230000/ad/BidPublicInfoService02` + `getBidPblancListInfoThng02` / `Cnstwk02` / `Servc02`
- TourAPI: `https://apis.data.go.kr/B551011/KorService2` (`areaBasedList2`, `searchFestival2`)

포털 명세가 다르면 `kprc.daejeon.collect.g2b.*` / `tour.*`로 바꿉니다.

## 그 외 대상 (아직 스텁)

| 키 | 화면 | 인터페이스 |
|---|---|---|
| `material-news` | 물가추이 관련 뉴스 | `MaterialNewsClient` |
| `busan-events` | 부산경남 전시·관광 | `BusanPlaceClient` |
| `busan-partners` | 부산경남 우수업체 | `BusanPartnerClient` |
| `daejeon-news` | 대전 지역이슈(게시판·보도) | `DaejeonNewsClient` — API-only 범위 밖 |
| `daegu-bids` | 대구경북 입찰 | `DaeguBidClient` |
| `gwangju-places` | 광주전라 장소·특산물 | `GwangjuPlaceClient` |

스텁은 `StubApiClients`에 있습니다. `ApiResult.status`: `NOT_CONNECTED`, `OK`, `EMPTY`, `FAILED`.

## 임시 메시지

클릭 대상은 `static/js/api-placeholder.js`입니다. 대전 입찰·관광은 `__KPRC_BRANCH.daejeonBids` / `daejeonTopics`가 `OK`이면 `kprcDaejeonBidPending` / `kprcTopicPending`이 false가 됩니다.

지회 HTML의 `/api/` 요청은 서버가 거절합니다. 키는 서버 수집에만 씁니다.
