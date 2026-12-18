package kr.or.kprc.local.integration.daejeon;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** 대전충청 35개 지자체 나라장터 입찰을 조회한다. 지회 공통 수집은 BranchG2bBidClient를 쓴다. */
@Component
public class G2bBidApiClient {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter ISO_MIN = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    /** 나라장터 공고 상세 URL. {no}·{ord}를 공고번호·차수로 바꾼다. */
    private static final String DETAIL = "https://www.g2b.go.kr/link/PNPE027_01/single/?bidPbancNo={no}&bidPbancOrd={ord}";

    /** 엑셀·Python 수집기 기준 35개 지자체(시·도 본청 + 시군구). */
    private static final List<Target> TARGETS = List.of(
            new Target("dj", "대전", "대전광역시", "6300000",
                    List.of("동구", "중구", "서구", "유성구", "대덕구")),
            new Target("sj", "세종", "세종특별자치시", "5690000", List.of()),
            new Target("cn", "충남", "충청남도", "6440000", List.of(
                    "천안시", "공주시", "보령시", "아산시", "서산시", "논산시", "계룡시", "당진시",
                    "금산군", "부여군", "서천군", "청양군", "홍성군", "예산군", "태안군")),
            new Target("cb", "충북", "충청북도", "6430000", List.of(
                    "청주시", "충주시", "제천시", "보은군", "옥천군", "영동군", "증평군", "진천군",
                    "괴산군", "음성군", "단양군")));

    private final DaejeonCollectProperties properties;
    private final ObjectMapper mapper;

    /** 대전 수집 설정과 JSON 매퍼를 받는다. */
    public G2bBidApiClient(DaejeonCollectProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
    }

    /** 대전·세종·충남·충북 입찰을 조회·정제해 저장용 맵으로 반환한다. */
    public Map<String, Object> fetchBidBlock(String serviceKey) {
        DaejeonCollectProperties.G2b g = properties.getG2b();
        RestClient client = PublicDataHttp.client(properties.getTimeout());
        LocalDateTime end = LocalDateTime.now(KST);
        // API 1회 조회 최대 7일(양 끝 포함). days=7이면 오늘 포함 7일이므로 시작은 6일 전 00:00.
        int days = Math.min(7, Math.max(1, g.getDays()));
        String inqryBgnDt = end.toLocalDate().minusDays(days - 1L).format(DateTimeFormatter.BASIC_ISO_DATE) + "0000";
        String inqryEndDt = end.toLocalDate().format(DateTimeFormatter.BASIC_ISO_DATE) + "2359";
        List<Map<String, Object>> collected = new ArrayList<>();

        for (String op : g.getOperations()) {
            String area = kindOf(op);
            for (int page = 1; page <= g.getMaxPages(); page++) {
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("numOfRows", g.getRows());
                params.put("pageNo", page);
                params.put("type", "json");
                params.put("inqryDiv", "1");
                params.put("inqryBgnDt", inqryBgnDt);
                params.put("inqryEndDt", inqryEndDt);
                JsonNode root = PublicDataHttp.getJson(client, mapper, g.getBaseUrl(), op, serviceKey, params);
                JsonNode items = PublicDataHttp.items(root);
                int count = 0;
                if (items.isArray()) {
                    for (JsonNode x : items) {
                        count++;
                        Map<String, Object> row = toItem(x, area);
                        if (row != null) {
                            collected.add(row);
                        }
                    }
                } else if (items.isObject() && !items.isEmpty()) {
                    count = 1;
                    Map<String, Object> row = toItem(items, area);
                    if (row != null) {
                        collected.add(row);
                    }
                }
                int total = PublicDataHttp.totalCount(root);
                if (count < g.getRows() || (total > 0 && page * g.getRows() >= total)) {
                    break;
                }
            }
        }

        List<Map<String, Object>> rows = dedupeAndLive(collected);
        rows.sort(Comparator
                .comparing((Map<String, Object> m) -> "마감".equals(String.valueOf(m.get("status"))))
                .thenComparing(m -> String.valueOf(m.getOrDefault("deadlineAt", "9"))));

        Map<String, Object> block = new LinkedHashMap<>();
        block.put("version", 1);
        block.put("branch", "daejeon");
        block.put("branchName", "대전충청지회");
        block.put("updatedAt", end.atZone(KST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        block.put("mode", "나라장터 입찰공고 API(공공데이터포털) 자동 수집");
        block.put("scope", "대전·세종·충남·충북 35개 지자체(시·도·시군구)가 수요기관인 입찰공고");
        block.put("links", searchLinks());
        block.put("sources", Map.of("g2b", "나라장터"));
        Map<String, Object> orgs = new LinkedHashMap<>();
        for (Target t : TARGETS) {
            orgs.put(t.key(), Map.of("region", t.region(), "name", t.top()));
        }
        block.put("orgs", orgs);
        block.put("items", rows);
        return block;
    }

    private Map<String, Object> toItem(JsonNode x, String area) {
        Match hit = matchAgency(PublicDataHttp.text(x, "dminsttNm"));
        if (hit == null) {
            hit = matchAgency(PublicDataHttp.text(x, "ntceInsttNm"));
        }
        String no = PublicDataHttp.text(x, "bidNtceNo");
        if (hit == null || no.isEmpty()) {
            return null;
        }
        String ord = PublicDataHttp.text(x, "bidNtceOrd");
        if (ord.isEmpty()) {
            ord = "000";
        }
        String title = PublicDataHttp.text(x, "bidNtceNm");
        if (title.isEmpty()) {
            return null;
        }
        String agency = firstNonBlank(PublicDataHttp.text(x, "dminsttNm"), PublicDataHttp.text(x, "ntceInsttNm"));
        String posted = normDate(PublicDataHttp.text(x, "bidNtceDt"));
        String close = dt14(PublicDataHttp.text(x, "bidClseDt"));
        String opening = dt14(PublicDataHttp.text(x, "opengDt"));
        long price = 0L;
        try {
            String raw = PublicDataHttp.text(x, "presmptPrce");
            if (!raw.isEmpty()) {
                price = (long) Double.parseDouble(raw);
            }
        } catch (NumberFormatException ignored) {
            price = 0L;
        }
        String now = LocalDateTime.now(KST).format(ISO_MIN);
        String status = !close.isEmpty() && close.compareTo(now) >= 0 ? "진행중" : "마감";
        String noticeType = PublicDataHttp.text(x, "ntceKindNm");
        if (noticeType.contains("취소")) {
            status = "취소";
        }

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", no + "-" + ord);
        item.put("no", no + "-" + ord);
        item.put("source", "g2b");
        item.put("urlType", "공고 상세");
        item.put("org", hit.key());
        item.put("region", hit.region());
        item.put("sido", hit.top());
        item.put("district", hit.district());
        item.put("title", title);
        item.put("agency", agency);
        item.put("kind", area);
        item.put("kindDetail", area);
        item.put("method", firstNonBlank(PublicDataHttp.text(x, "cntrctCnclsMthdNm"), PublicDataHttp.text(x, "bidMethdNm")));
        item.put("noticeType", noticeType);
        item.put("posted", posted);
        item.put("deadline", close.length() >= 10 ? close.substring(0, 10) : "");
        item.put("deadlineAt", close);
        item.put("openAt", opening);
        item.put("priceWon", price);
        item.put("price", formatWon(price));
        item.put("status", status);
        item.put("url", DETAIL.replace("{no}", no).replace("{ord}", ord));
        item.put("eligible", List.of(hit.region()));
        return item;
    }

    private static List<Map<String, Object>> dedupeAndLive(List<Map<String, Object>> collected) {
        Map<String, Map<String, Object>> best = new LinkedHashMap<>();
        for (Map<String, Object> x : collected) {
            String noticeType = String.valueOf(x.getOrDefault("noticeType", ""));
            String no = String.valueOf(x.get("no"));
            String base = no.contains("-") ? no.substring(0, no.lastIndexOf('-')) : no;
            if (noticeType.contains("취소")) {
                best.remove(base);
                continue;
            }
            Map<String, Object> prev = best.get(base);
            if (prev == null || String.valueOf(x.get("no")).compareTo(String.valueOf(prev.get("no"))) >= 0) {
                best.put(base, x);
            }
        }
        List<Map<String, Object>> live = new ArrayList<>();
        for (Map<String, Object> x : best.values()) {
            if ("진행중".equals(x.get("status"))) {
                live.add(x);
            }
        }
        return live;
    }

    private static Map<String, String> searchLinks() {
        Map<String, String> links = new LinkedHashMap<>();
        for (Target t : TARGETS) {
            links.put(t.key(), "https://www.g2b.go.kr/link/FIUA006_01/single/?untySrchSeCd=BK&instCd=" + t.code()
                    + "&hghrkInstCd=" + t.code() + "&urlSrchSeCd=hghrkInstCd");
        }
        return links;
    }

    /**
     * 수요·공고기관명이 35개 지자체(본청·시군구) 또는 그 소속기관이면 매칭.
     * "충청남도교육청"처럼 시·도명에 붙여 쓴 다른 기관은 제외.
     */
    static Match matchAgency(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) {
            return null;
        }
        for (Target t : TARGETS) {
            if (!n.equals(t.top()) && !n.startsWith(t.top() + " ")) {
                continue;
            }
            String rest = n.substring(t.top().length()).trim();
            for (String sub : t.subs()) {
                if (rest.equals(sub) || rest.startsWith(sub + " ")) {
                    return new Match(t.key(), t.region(), t.top(), sub);
                }
            }
            return new Match(t.key(), t.region(), t.top(), "");
        }
        return null;
    }

    private static String kindOf(String op) {
        String o = op.toLowerCase(Locale.ROOT);
        if (o.contains("thng")) {
            return "물품";
        }
        if (o.contains("cnstwk")) {
            return "공사";
        }
        if (o.contains("servc")) {
            return "용역";
        }
        return "기타";
    }

    private static String normDate(String raw) {
        String digits = raw == null ? "" : raw.replaceAll("\\D", "");
        if (digits.length() >= 8) {
            return digits.substring(0, 4) + "-" + digits.substring(4, 6) + "-" + digits.substring(6, 8);
        }
        return "";
    }

    private static String dt14(String raw) {
        String digits = raw == null ? "" : raw.replaceAll("\\D", "");
        if (digits.length() >= 12 && !digits.startsWith("0000")) {
            return digits.substring(0, 4) + "-" + digits.substring(4, 6) + "-" + digits.substring(6, 8)
                    + "T" + digits.substring(8, 10) + ":" + digits.substring(10, 12);
        }
        if (digits.length() >= 8) {
            return digits.substring(0, 4) + "-" + digits.substring(4, 6) + "-" + digits.substring(6, 8) + "T00:00";
        }
        return "";
    }

    private static String formatWon(long n) {
        if (n < 1_000_000L) {
            return "";
        }
        long eok = n / 100_000_000L;
        long man = (n % 100_000_000L) / 10_000L;
        StringBuilder sb = new StringBuilder("추정가격 ");
        if (eok > 0) {
            sb.append(eok).append("억 ");
        }
        if (man > 0) {
            sb.append(String.format(Locale.KOREA, "%,d", man)).append("만");
        }
        return sb.toString().trim() + "원";
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : (b == null ? "" : b);
    }

    /** 시·도 본청. code는 나라장터 기관코드, subs는 시군구. */
    private record Target(String key, String region, String top, String code, List<String> subs) {
    }

    /** 매칭된 기관. district는 시군구, 본청이면 빈 문자열. */
    record Match(String key, String region, String top, String district) {
    }
}
