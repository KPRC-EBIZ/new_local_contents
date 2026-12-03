# 목업 데이터 현황

2026-12-02 이후 기본 실행에는 목업 행이 없습니다. 제거 내역과 이후 연동 위치는 [MOCK_DATA_REMOVAL_REPORT.md](MOCK_DATA_REMOVAL_REPORT.md)에 있습니다.

```text
shell.jsp
  └─ window.__KPRC_FEED     ScreenFeedService, 상태 NOT_CONNECTED
  └─ data-source.js         빈 배열 보정, "DB 연동 예정입니다."
  └─ app-05.js ~ app-12.js  피드를 읽어 기존 화면을 그림
  └─ /branch-documents/{지회}
```

| 데이터 | 기본 실행 | 테스트 전용 |
|---|---|---|
| 공지, 카드뉴스, 워크북 가격 | `Empty*DataProvider`가 빈 목록 | `src/test/resources/fixtures/*.json` |
| 화면 상수 `ITEMS`, `SAMPLE`, `NOTICES` 등 | 피드의 빈 배열 | `fixtures/ui/app-05.js`, `app-06.js`, `app-08.js` |
| 지회 시황·입찰·업체·전시 샘플 | 해당 배열을 비움 | `fixtures/branch/orig-*.html` |
| API 스텁 | `NOT_CONNECTED`, 가상 본문 없음 | 없음 |

지회 소개, 연락처, 업무 절차, 로고, 지도는 그대로입니다. 대전충청 안내 문안의 성심당, 부산경남 조사용역 실적 표와 산업 카드는 샘플인지 확정하지 못해 남겨 두었습니다.

아래 표는 제거 전 분석입니다. 현재 화면 위치와 다릅니다.

## 1. 제거 전 경로

사용자가 보는 본문, 가격, 차트, 공지, 카드, 지회 콘텐츠는 원본에서 분리한 스크립트와 지회 HTML이 그립니다.

```text
shell.jsp
  └─ original-body.jsp          고정 레이아웃, 로고 이미지
  └─ app-05.js ~ app-12.js      화면에 실제로 쓰이는 데이터
  └─ /branch-documents/{지회}   지회 HTML 원본
```

서버의 Mock 제공자는 같은 원본에서 일부를 다시 읽어 모델에 넣습니다. JSP는 `route`만 출력합니다. `notices`, `cardNews`, `priceItems`는 화면에 찍히지 않습니다.

| 서버 데이터 | 파일 | 화면 사용 |
|---|---|---|
| 공지 4건 | `src/main/resources/fixtures/notices.json` | 사용하지 않음. `/notices/{번호}`가 0~3인지 검사할 때만 사용 |
| 카드뉴스 8건 | `src/main/resources/fixtures/card-news.json` | 사용하지 않음. 화면 카드는 로드 후 스크립트가 다시 구성 |
| 워크북 가격 | `src/main/resources/fixtures/sample-prices.json` | 사용하지 않음. 화면은 `app-06.js`의 `SAMPLE`을 사용 |
| 지회 구역 이름 | `MockBranchSampleProvider` | 사용하지 않음. 구역 목록만 있는 표식 |
| API 스텁 | `StubApiClients` | 호출되지 않음. 클릭은 안내 창만 연다 |

따라서 DB를 붙일 때 Java 구현체만 바꾸면 화면 숫자는 바뀌지 않습니다. 화면 스크립트의 상수 또는 지회 HTML을 서버 조회 결과로 바꾸거나, 그 결과를 스크립트가 읽게 연결해야 합니다.

## 2. 유형

한 항목이 여러 유형에 동시에 해당할 수 있습니다.

| 유형 | 이 프로젝트에서의 의미 |
|---|---|
| 원본 HTML 기반 목업 | 원본 스크립트·지회 HTML에 있던 값을 그대로 둔 것 |
| 신규 목업 | 이번 MVP를 만들며 새로 만든 데이터. 해당 없음 |
| 가공 목업 | 원본 기준값으로 화면에서 다시 계산한 값 |
| DB 대체 데이터 | 이후 SQL 조회로 바꿀 영역 |
| API 대체 데이터 | 이후 외부 응답으로 바꿀 영역 |
| 정적 콘텐츠 | 메뉴, 주소, 슬로건, 로고, 지도처럼 고정할 내용 |
| 임시 기능 | 연동 전 안내 창, `/api/` 호출 거절 |
| 출처 확인 불가 | 원본 안에 있으나 조사 원천이 문장으로만 남아 있는 값 |

이번 개발에서 가격, 공지, 업체, 지역 데이터를 새로 만들지 않았습니다. 화면에 없는 값은 Java 쪽에도 없습니다.

## 3. 메인 화면

### 3.1 두 개의 가격 원본

| 이름 | 위치 | 내용 | 화면 |
|---|---|---|---|
| `ITEMS` | `static/js/app-05.js` | 레미콘, 이형철근, 알루미늄판. 24개월 기준값, 지역 계수, 시드 노이즈 | 지역별가격의 자재 표, 예전 분석 계산 |
| `SAMPLE` | `static/js/app-06.js`와 같은 내용의 `fixtures/sample-prices.json` | 철근, 레미콘, 아스콘, 철스크랩. 2025.12~2026.11, 부산·대전·대구·광주 | 홈 가격 카드, 주요자재가격, 물가추이, 월별 표, CSV |

`ITEMS`의 `series()`는 `base × 규격계수 × 지역계수 × 시드 노이즈`로 지역 가격을 만듭니다. 원본에 있던 계산이며, 이번 작업에서 식을 바꾸지 않았습니다. 가공 목업이자, 지역별가격 화면의 DB 대체 후보입니다.

`SAMPLE`은 원본 주석이 “업로드한 워크북 스냅샷”이라고 적은 값입니다. 홈과 주요자재가격, 추이 프로그램은 이 값을 사용합니다. `CATALOG` 36행 중 `rebar`, `remicon`, `ascon`, `scrap` 네 행만 월별 이력이 있고, 나머지 부산 단일 가격은 `CATALOG`에만 있습니다. 부산이 아닌 지역은 `자료 미제공`입니다. 액화가스는 `null`입니다.

| 페이지 | 메뉴 | 세부 영역 | 현재 사용 데이터 | 데이터 출처 | 데이터 관리 위치 | 향후 처리 방식 |
|---|---|---|---|---|---|---|
| 홈 | 주요자재가격 | 품목 카드, 지역 비교, 12개월 그래프 | 철근·레미콘·아스콘·철스크랩 월별 값 | 원본 HTML 기반 목업, DB 대체 | `app-06.js` `SAMPLE` | `PriceDataProvider` 조회 결과를 이 상수 자리에 연결 |
| 홈 | 카드뉴스 | PC 카드 목록 | 로드 후 `#analysis` 카드 제거, `SAMPLE` 4품목 카드 추가 | 원본 HTML 기반 목업, 가공 목업, DB 대체 | `app-05.js` `CARDS`, `app-06.js` 91행 근처 | 카드 조회 결과로 교체. Java `card-news.json`은 가공 전 8건이라 화면과 다름 |
| 홈 | 카드뉴스 | 포스터 2장 | 활용 안내, 주요 업무 | 원본 HTML 기반 목업, 정적 콘텐츠 | `app-05.js` `CARDNEWS`, `POSTERS` | 이미지 포함 콘텐츠로 유지하거나 별도 콘텐츠 조회로 분리 |
| 홈 | 로컬알림 | 공지 4건 | 지회, 제목, 날짜 | 원본 HTML 기반 목업, DB 대체 | `app-05.js` `NOTICES` | `NoticeDataProvider`. 화면 상수는 별도 연결 필요 |
| 홈 | 지회 바로가기 | 지도, 관할, 주소, 전화 | 4개 지회 연락처 | 정적 콘텐츠 | `app-05.js` `BR`, `TILES`, `KMAP` | 유지. 연락처 변경 시에만 수정 |
| 주요자재가격 | 품목 표 | 36개 대표 품목 | 분류, 품목, 규격, 단위, 부산 단일가 또는 네 지역 최신값 | 원본 HTML 기반 목업, DB 대체 | `app-06.js` `CATALOG`, `SAMPLE` | 품목 마스터와 가격 조회로 분리 |
| 물가추이 | 그래프·월별 표·CSV | 선택 품목의 지역·월 값 | `SAMPLE` 원값. 증감은 화면에서 계산 | 원본 HTML 기반 목업, 가공 목업, DB 대체 | `app-06.js` `renderTest`, `export-prices` | 같은 월·지역 배열을 DB 결과로 교체하면 CSV도 따라감 |
| 물가추이 | 시황 / AI분석 | 품목별 문안 | 고정 문단과 외부 보고서 링크 | 원본 HTML 기반 목업, API 대체 | `app-06.js` `RESEARCH` | 시황·분석 API 또는 콘텐츠 조회로 교체 |
| 물가추이 | 관련 뉴스 | 품목당 기사 3건 | 제목, 출처, 날짜, 요약, 원문 URL | 원본 HTML 기반 목업, API 대체 | `app-08.js` `MATERIAL_NEWS` | `MaterialNewsClient`. 원문 클릭은 현재 안내 창 |
| 지역별가격 | 자재 탭 | 레미콘·이형철근·알루미늄과 추가 4품목 | `ITEMS` 계산값과 `MATS2` 고정 행 | 원본 HTML 기반 목업, 가공 목업, DB 대체 | `app-05.js` `ITEMS`, `series`, `MATS2` | `SAMPLE`과 합치지 말 것. 별도 조회 |
| 지역별가격 | 생활물가 탭 | 쌀, 달걀, 우유, 배추, 돼지고기, 세탁세제 | 4개 지역 가격 | 원본 HTML 기반 목업, DB 대체 | `app-05.js` `LIVING` | 별도 조회 |
| 공지사항 | 목록·상세 | 같은 4건 | `NOTICES` | 원본 HTML 기반 목업, DB 대체 | `app-05.js` | 상세 본문은 원본에 없고 제목·날짜만 있음 |
| 입찰정보 | 메인 입찰 화면 | 지회별 16건 | 제목에 “(예시)”가 붙은 행 | 원본 HTML 기반 목업, DB 대체 | `app-05.js` `BIDS` | 지회 문서 안의 입찰표와 다른 데이터. 합치지 말 것 |
| 광고 | 광고 화면 | 해송스틸, 한밭레미콘, 달구벌알미늄, 무등건자재 | 가상 업체 | 원본 HTML 기반 목업, 정적 콘텐츠 | `app-05.js` `ADS` | 원본에 있던 예시. 요청 없이 삭제하지 않음 |
| 주요시황 | 브리핑 카드 | 철근, 레미콘, 알루미늄, 계획 문구 | `flag`가 `demo` 또는 `plan` | 원본 HTML 기반 목업 | `app-05.js` `MARKET` | 콘텐츠 조회로 바꿀 후보. 현재 API 대상으로 지정되지 않음 |

모바일 홈의 가격·공지·생활물가는 `app-12.js`가 위 상수를 그대로 참조합니다. 별도 숫자 원본은 없습니다.

## 4. 지회 화면

지회 본문은 `src/main/resources/branch/orig-{busan,daejeon,daegu,gwangju}.html`입니다. 서버는 이 파일을 읽어 iframe으로 보냅니다.

| 페이지 | 메뉴 | 세부 영역 | 현재 사용 데이터 | 데이터 출처 | 데이터 관리 위치 | 향후 처리 방식 |
|---|---|---|---|---|---|---|
| 부산경남 | 지금 주목할 지역 시황 | 시황·지역뉴스·안내 3행 | “게시 예시 · 실제 기사 아님” | 원본 HTML 기반 목업, DB 대체 | `orig-busan.html` `#market` | DB 조회로 교체 |
| 부산경남 | 입찰정보 | 부산시 공고 표 | 공고일, 공고명, 추정가격, 상태. 화면 문구는 “2026.11.09 기준 실제 공고” | 원본 HTML 기반 목업, DB 대체 | `orig-busan.html` `#bids` | DB 조회로 교체. 메인 `BIDS`와 다름 |
| 부산경남 | 지역별 산업 | 산업 카드와 배경 사진 | 카드 문구, 위키미디어 이미지 URL | 원본 HTML 기반 목업, 정적 콘텐츠 | `orig-busan.html` `#industryCards` | 콘텐츠 유지. 사진 출처 링크는 그대로 둠 |
| 부산경남 | 전시·관광 | 행사 카드 | 카드 본문 | 원본 HTML 기반 목업, API 대체 | `orig-busan.html` `#eventCards` | `BusanPlaceClient`. 클릭 시 안내 창 |
| 부산경남 | 우수업체 | 업체 카드 | 카드 본문 | 원본 HTML 기반 목업, API 대체 | `orig-busan.html` `#partners` | `BusanPartnerClient`. 사진 출처 링크는 안내 창에서 제외 |
| 대전충청 | 구독·품목등재 | 자료 이미지와 품목 설명 | 문서에 포함된 이미지와 `__KPRC_INITIAL__` | 원본 HTML 기반 목업, DB 대체 | `orig-daejeon.html` | 이미지·품목 조회로 교체 |
| 대전충청 | 지역우수기업 | 자료 이미지 | 문서에 포함된 이미지 | 원본 HTML 기반 목업, DB 대체 | `orig-daejeon.html` | 이미지 조회로 교체 |
| 대전충청 | 지역정보 | 전시·회의, 경제뉴스, 입찰, 관광 | `__KPRC_INITIAL__.regional` 등 저장본 | 원본 HTML 기반 목업, DB 대체, API 대체 | `orig-daejeon.html` 상단 JSON | 뉴스·분야 목록은 `DaejeonNewsClient`, `DaejeonTopicClient`. 입찰 목록은 DB 후보 |
| 대전충청 | 지역정보 | 원문 대조 버튼 | `POST /api/region-content/recheck` | API 대체, 임시 기능 | 같은 파일의 `[data-probe]` | 현재는 안내 창. 문서 자신의 fetch 대체도 재확인 요청은 실패로 처리 |
| 대구경북 | 품목수록·구독 | 현황 문구·수치 | 문서 본문 | 원본 HTML 기반 목업, DB 대체 | `orig-daegu.html` | DB 조회로 교체 |
| 대구경북 | 우수업체 | 파트너 카드 | 문서 본문 | 원본 HTML 기반 목업, DB 대체 | `orig-daegu.html` `#partners` | DB 조회로 교체 |
| 대구경북 | 지역정보 | 용역 의뢰기관, 산업 키워드 | 문서 본문 | 원본 HTML 기반 목업, DB 대체 | `orig-daegu.html` | DB 조회로 교체 |
| 대구경북 | 입찰정보 | 목록 4건 | “[화면 예시]” 공사·물품·용역. 마감일은 비어 있음 | 원본 HTML 기반 목업, API 대체 | `orig-daegu.html` `sample` 배열, `BID_API_ENDPOINT` | `DaeguBidClient`. 엔드포인트가 빈 문자열이라 지금은 호출하지 않음. 행 클릭은 안내 창 |
| 광주전라 | 원가계산·시가조사 | 조사 분야 사례 | 문서 안 사례 목록 | 원본 HTML 기반 목업, DB 대체 | `orig-gwangju.html` `#casegrid` | DB 조회로 교체 |
| 광주전라 | 구독·품목등재 | 자료 이용 현황, 광고회원 카드 | “카드 예시” 3건과 현황 막대 | 원본 HTML 기반 목업, DB 대체 | `orig-gwangju.html` `data` 배열과 현황 마크업 | DB 조회로 교체 |
| 광주전라 | 지역산업 | 산업 정보 | 문서 본문 | 원본 HTML 기반 목업, DB 대체 | `orig-gwangju.html` | DB 조회로 교체 |
| 광주전라 | 전시·지역정보 | 장소·특산물 | `#sightgrid`를 채우는 지역별 목록 | 원본 HTML 기반 목업, API 대체 | `orig-gwangju.html` | `GwangjuPlaceClient`. 카드 클릭은 안내 창 |
| 광주전라 | 전시·지역정보 | 나라장터 공고 | `/api/bids` 호출 | API 호출 코드, 임시 기능 | `orig-gwangju.html` `loadBids` | 이번 범위의 API 대상이 아님. 서버가 `/api/`를 거절해 원본의 미연결 문구가 남음 |

지회 소개, 오시는 길, 상담 안내, 메뉴 문구는 정적 콘텐츠입니다.

## 5. 임시 기능

| 기능 | 위치 | 동작 |
|---|---|---|
| 연동 전 안내 창 | `static/js/api-placeholder.js`, `views/common/api-placeholder-modal.jsp`, `templates/api-placeholder-modal.html` | 지정 요소 클릭 시 한 번만 표시 |
| 안내 대상 | 관련 뉴스 원문, 부산 행사 카드, 부산 업체 카드, 대전 `[data-probe]`, 대전 지역정보 일부, 대구 `#bid-rows tr`, 광주 `#sightgrid` 카드 | 메뉴·탭·필터는 대상이 아님 |
| `/api/` 거절 | `BranchDocumentController`가 지회 문서 `<head>`에 삽입 | 광주 공고 조회와, 대전 스크립트가 다시 감싸기 전의 호출을 막음 |
| 대전 내장 응답 | `orig-daejeon.html`의 fetch 래퍼 | `/api/region-content` 등은 `__KPRC_INITIAL__`로 응답. 외부 호출은 하지 않음 |

API 설정 키는 `application.yml`의 `kprc.api.*`이며 기본값은 빈 문자열입니다. 브라우저로 전달하지 않습니다.

## 6. 이후 수정 위치

1. 화면 숫자를 바꾸려면 `app-05.js`, `app-06.js`, `app-08.js`의 상수와 지회 HTML을 서버 결과와 연결합니다.
2. Java `Mock*DataProvider`는 그 연결 뒤 같은 DTO를 채우는 DB 구현체로 바꿉니다. 지금 단계의 JSON은 화면 원본이 아닙니다.
3. `card-news.json`을 그대로 DB 결과로 쓰면 안 됩니다. 화면은 그 8건에서 분석 카드를 빼고 가격 카드 4건을 더한 상태입니다.
4. `ITEMS` 계산 가격과 `SAMPLE` 워크북 가격을 하나의 테이블로 합치지 않습니다.
5. 메인 `BIDS`, 부산 `#bids`, 대구 예시 4건, 광주 `/api/bids`는 서로 다른 목록입니다.
6. 안내 창은 API 키마다 `api-placeholder.js`의 `RULES`에서 제거합니다. 전체 제거 절차는 `docs/api.md`에 있습니다.
