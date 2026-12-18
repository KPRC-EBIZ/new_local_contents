package kr.or.kprc.local.integration.g2b;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kr.or.kprc.local.integration.daejeon.PublicDataHttp;
import kr.or.kprc.local.integration.g2b.BranchBidCatalog.Branch;
import kr.or.kprc.local.integration.g2b.BranchBidCatalog.Match;
import kr.or.kprc.local.integration.g2b.BranchBidCatalog.Target;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** 지회 수요기관 나라장터 입찰공고를 모아 스냅샷 블록으로 만든다. */
@Component
public class BranchG2bBidClient {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter ISO_MIN = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    /** 나라장터 공고 상세 URL. {no}·{ord}를 공고번호·차수로 바꾼다. */
    private static final String DETAIL =
            "https://www.g2b.go.kr/link/PNPE027_01/single/?bidPbancNo={no}&bidPbancOrd={ord}";

    private final BranchBidCollectProperties properties;
    private final ObjectMapper mapper;

    /** 수집 설정과 JSON 매퍼를 받는다. */
    public BranchG2bBidClient(BranchBidCollectProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
    }

    /** 지회 범위의 입찰을 조회·정제해 저장용 맵으로 반환한다. */
    public Map<String, Object> fetchBidBlock(String branchId, String serviceKey) {
        Branch branch = BranchBidCatalog.BRANCHES.get(branchId);
        if (branch == null) {
            throw new IllegalArgumentException("지원하지 않는 지회: " + branchId);
        }
        BranchBidCollectProperties.G2b g = properties.getG2b();
        RestClient client = PublicDataHttp.client(properties.getTimeout());
        LocalDateTime end = LocalDateTime.now(KST);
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
                        Map<String, Object> row = toItem(branch, x, area);
                        if (row != null) {
                            collected.add(row);
                        }
                    }
                } else if (items.isObject() && !items.isEmpty()) {
                    count = 1;
                    Map<String, Object> row = toItem(branch, items, area);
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

        // 광주: 7일 창의 마감 공고도 저장 → 화면에서 「진행 중」/「최근」으로 나눔.
        // 그 외 지회: 진행중만 저장(운영표).
        boolean keepClosed = "gwangju".equals(branch.id());
        List<Map<String, Object>> rows = dedupeAndFilter(collected, keepClosed);
        rows.sort(Comparator
                .comparing((Map<String, Object> m) -> "마감".equals(String.valueOf(m.get("status"))))
                .thenComparing(m -> String.valueOf(m.getOrDefault("deadlineAt", "9"))));

        Map<String, Object> block = new LinkedHashMap<>();
        block.put("version", 1);
        block.put("branch", branch.id());
        block.put("branchName", branch.name());
        block.put("updatedAt", end.atZone(KST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        block.put("updated", end.atZone(KST).format(DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")));
        block.put("mode", keepClosed
                ? "나라장터 입찰공고 API 자동 수집(진행 중·마감 포함, 최근 7일)"
                : "나라장터 입찰공고 API(공공데이터포털) 자동 수집");
        block.put("note", keepClosed
                ? branch.scope() + ". 마감 공고는 「최근 공고」에 표시"
                : branch.scope());
        block.put("scope", branch.scope());
        block.put("links", searchLinks(branch));
        block.put("sources", Map.of("g2b", "나라장터"));
        Map<String, Object> orgs = new LinkedHashMap<>();
        for (Target t : branch.targets()) {
            orgs.put(t.key(), Map.of("region", t.region(), "name", t.top()));
        }
        block.put("orgs", orgs);
        block.put("items", rows);
        return block;
    }

    private Map<String, Object> toItem(Branch branch, JsonNode x, String area) {
        Match hit = BranchBidCatalog.matchAgency(branch, PublicDataHttp.text(x, "dminsttNm"));
        if (hit == null) {
            hit = BranchBidCatalog.matchAgency(branch, PublicDataHttp.text(x, "ntceInsttNm"));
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
        String deadline = close.length() >= 10 ? close.substring(0, 10) : "";

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", no + "-" + ord);
        item.put("no", no + "-" + ord);
        item.put("source", "g2b");
        item.put("urlType", "공고 상세");
        item.put("org", hit.key());
        item.put("region", hit.region());
        item.put("agencyRegion", hit.region());
        item.put("sido", hit.top());
        item.put("district", hit.district());
        item.put("title", title);
        item.put("agency", agency);
        item.put("kind", area);
        item.put("kindDetail", area);
        item.put("type", area);
        item.put("method", firstNonBlank(PublicDataHttp.text(x, "cntrctCnclsMthdNm"), PublicDataHttp.text(x, "bidMethdNm")));
        item.put("noticeType", noticeType);
        item.put("posted", posted);
        item.put("deadline", deadline);
        item.put("deadlineAt", close);
        item.put("openAt", opening);
        item.put("priceWon", price);
        item.put("price", formatWon(price));
        item.put("status", status);
        item.put("url", DETAIL.replace("{no}", no).replace("{ord}", ord));
        List<String> eligible = List.of(hit.region());
        item.put("eligible", eligible);
        item.put("eligibleRegions", eligible);
        return item;
    }

    private static List<Map<String, Object>> dedupeAndFilter(List<Map<String, Object>> collected, boolean keepClosed) {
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
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> x : best.values()) {
            String status = String.valueOf(x.get("status"));
            if ("진행중".equals(status) || (keepClosed && "마감".equals(status))) {
                out.add(x);
            }
        }
        return out;
    }

    private static Map<String, String> searchLinks(Branch branch) {
        Map<String, String> links = new LinkedHashMap<>();
        for (Target t : branch.targets()) {
            links.put(t.key(), "https://www.g2b.go.kr/link/FIUA006_01/single/?untySrchSeCd=BK&instCd=" + t.code()
                    + "&hghrkInstCd=" + t.code() + "&urlSrchSeCd=hghrkInstCd");
        }
        return links;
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
}
