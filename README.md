# 한국물가협회 로컬콘텐츠 MVP

원본 `★26.11로컬컨텐츠_통합.html`의 화면과 기능을 유지하는 독립 웹 애플리케이션입니다. 기존 협회 홈페이지, 운영 데이터베이스, 외부 API에는 연결하지 않습니다.

## 기술 스택

| 구분 | 버전 |
|---|---|
| Java | 17 (요구 버전) |
| Spring Boot | 4.1.3 |
| Embedded Tomcat | 11.0.27 (Boot BOM) |
| JSP / JSTL | Jasper, JSTL API 3.0.2, GlassFish JSTL 3.0.1 |
| JSON | Jackson 3.1.8 (`tools.jackson`, Boot 4 기본) |
| 빌드 | Maven Wrapper 3.9.11 |
| 패키징 | 실행 가능한 WAR `target/local-content.war` |

Spring Boot 4는 MVC와 Jackson을 분리하므로 `spring-boot-starter-jackson`을 추가했습니다. Boot 버전과 Tomcat 버전은 바꾸지 않았습니다.

## 디렉터리

```text
src/main/java/kr/or/kprc/local
  common        공통 라우팅, 보안 헤더
  home 화면은 common.web.ShellController 가 담당
  notice        공지 DTO, 서비스, 빈 데이터 제공자
  cardnews      카드뉴스
  price         워크북 가격
  branch        지회 원본 문서와 연동 예정 구역
  integration.api  API 인터페이스와 스텁
src/main/resources/static   원본 CSS, JavaScript
src/main/resources/branch   지회 HTML
src/test/resources/fixtures 테스트 전용 원본 샘플. 실행 WAR에는 포함되지 않음
src/main/webapp/WEB-INF/views  셸 JSP
```

화면은 하나의 셸 JSP가 원본 본문과 스크립트를 그대로 실행합니다. 해시 주소는 서버 경로로 바뀌고, 뒤로 가기는 `history` API를 사용합니다. 지회 문서는 iframe `srcdoc` 대신 `/branch-documents/{지회}`로 제공합니다.

## 실행

프로젝트 요구 버전은 JDK 17입니다. `pom.xml`의 `java.version`이 17이고, 별도의 컴파일러 플러그인 설정은 없습니다. Spring Boot 부모가 이 값으로 소스와 타깃 릴리스를 정합니다.

이번 저장소에서 빌드와 실행을 확인한 명령의 런타임은 Java 21.0.11입니다. 컴파일러는 `release 17`로 소스와 타깃을 맞춥니다.

```powershell
java -version
.\mvnw.cmd "-Dfile.encoding=UTF-8" test package
java -jar target\local-content.war
```

접속 주소는 http://localhost:8080/ 입니다. 포트는 환경변수 `SERVER_PORT`로 바꿉니다.

## 주소

| 화면 | 경로 |
|---|---|
| 홈 | `/` |
| 주요자재가격 | `/prices` |
| 물가추이 프로그램 | `/prices/trend/{itemId}` |
| 지역별가격 | `/regional` |
| 생활물가 | `/living` |
| 공지 목록·상세 | `/notices`, `/notices/{번호}` |
| 시황 수신 | `POST /api/local-market` |
| AI 분석 수신 | `POST /api/local-analysis` |
| 관련 뉴스 수신 | `POST /api/local-news` |
| 지회 | `/branches/{busan\|daejeon\|daegu\|gwangju}` |
| 지회 하위 | `/branches/{지회}/{section}` |

지회 하위 키는 원본과 같습니다. 부산경남은 `services`, `market`, `region`, `specialties`, `events`, `bids`, `partners`입니다. 대전충청은 `member`, `cost`, `partners`, `intro`, `region`입니다. 대구경북은 `intro`, `ad`, `partners`, `cost`, `local`, `bids`입니다. 광주전라는 `intro`, `service`, `publication`, `industry`, `news`, `contact`입니다.

## DB와 API

연동 절차는 [docs/db.md](docs/db.md), [docs/api.md](docs/api.md)에 있습니다.

API가 필요한 요소를 누르면 `현재 API 연동 전입니다.` 창이 한 번 열리고, 확인을 누르면 닫힙니다. 메뉴 이동, 탭, 필터는 막지 않습니다.

## 검증 결과

2026-12-02 기록은 Java 17.0.12에서 `mvnw test` 3건이 성공했고, `java -jar target/local-content.war`가 Tomcat 11.0.27로 기동했다는 내용입니다. 기동 로그에 예외는 없었습니다. DB와 API 키 없이 실행됩니다.

2026-12-03에 이 저장소에서 다시 확인한 런타임은 Java 21.0.11입니다. 요구 버전 JDK 17과 구분합니다.

기본 실행은 공지·가격·카드가 비어 있습니다. 화면에는 `DB 연동 예정입니다.`가 표시되고, API 대상 클릭만 `현재 API 연동 전입니다.`를 엽니다. 단위 테스트는 빈 조회, 테스트 자원에만 있는 샘플 4건, 경로 변환, API `NOT_CONNECTED`를 확인합니다.

브라우저 너비 412px에서 확인한 항목:

- 홈, 주요자재가격, 물가추이, 지역별 가격, 생활물가, 공지, 입찰, 시황, 광고
- 부산경남, 대전충청, 대구경북, 광주전라 문서
- 가격 숫자와 `NaN`이 위 화면에 나오지 않음
- 물가추이 `관련 뉴스`와 네 지회의 API 대상 클릭 시 안내 창이 열리고 확인 후 닫힘

PC 너비와 지회 하위 메뉴를 하나씩 누르는 검증은 이번 실행에서 하지 않았습니다. 자세한 범위는 [docs/MOCK_DATA_REMOVAL_REPORT.md](docs/MOCK_DATA_REMOVAL_REPORT.md)에 있습니다.

## 원본 대비 변경

- 해시 주소를 서버 경로로 바꿨습니다. 화면 스크립트의 렌더링은 유지합니다.
- 지회 문서를 별도 URL로 제공합니다. `about:srcdoc` 보정 스크립트는 넣지 않습니다.
- 지회 문서의 `/api/` 호출은 거절하고 원본의 대체 화면을 유지합니다.
- API 대상 클릭에만 공통 안내 창을 추가했습니다.
- 원본 HTML 파일은 수정하지 않았습니다.

픽셀 단위로 원본 파일과 나란히 비교하지는 않았습니다. 원본은 로컬 파일 경로의 단일 HTML이고, 구현 화면은 같은 CSS와 스크립트를 사용합니다.

## 아직 하지 않은 것

- 운영 DB 접속과 SQL 실행
- 외부 API 실호출
- 로그인, 권한, 관리자 화면
- 기존 kprc.or.kr 홈페이지와의 통합
- PC 너비 레이아웃과 지회 하위 메뉴, CSV 다운로드를 브라우저로 하나씩 누르는 검증
