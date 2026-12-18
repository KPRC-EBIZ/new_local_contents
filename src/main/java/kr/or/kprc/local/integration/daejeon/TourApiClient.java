package kr.or.kprc.local.integration.daejeon;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** 한국관광공사 KorService2로 대전충청 장소·축제를 수집한다. */
@Component
public class TourApiClient {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter DAY = DateTimeFormatter.BASIC_ISO_DATE;
    /** 주소에서 시·군·구 이름을 뽑는다. */
    private static final Pattern DISTRICT = Pattern.compile(
            "(?:대전광역시|세종특별자치시|충청남도|충청북도|충남|충북)?\\s*([가-힣]+(?:시|군|구))");

    private final DaejeonCollectProperties properties;
    private final ObjectMapper mapper;

    /** 관광 수집 설정과 JSON 매퍼를 받는다. */
    public TourApiClient(DaejeonCollectProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
    }

    /** 지역별 장소·축제 스냅샷 맵을 만든다. 저장은 호출 쪽이 한다. */
    public Map<String, Object> fetchTourSnapshot(String serviceKey) {
        DaejeonCollectProperties.Tour tour = properties.getTour();
        RestClient client = PublicDataHttp.client(properties.getTimeout());
        List<Map<String, Object>> places = new ArrayList<>();
        List<Map<String, Object>> festivals = new ArrayList<>();

        for (Map.Entry<String, String> region : tour.getRegionCodes().entrySet()) {
            places.addAll(fetchPlaces(client, serviceKey, region.getKey(), region.getValue(), "12", "관광지"));
            places.addAll(fetchPlaces(client, serviceKey, region.getKey(), region.getValue(), "14", "문화시설"));
            festivals.addAll(fetchFestivals(client, serviceKey, region.getKey(), region.getValue()));
        }

        Map<String, Object> snap = new LinkedHashMap<>();
        snap.put("version", 1);
        snap.put("branch", "daejeon");
        snap.put("updatedAt", java.time.ZonedDateTime.now(KST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        snap.put("mode", "한국관광공사 국문 관광정보 서비스(KorService2) API 수집");
        snap.put("source", "한국관광공사 TourAPI");
        snap.put("places", places);
        snap.put("festivals", festivals);
        return snap;
    }

    private List<Map<String, Object>> fetchPlaces(RestClient client, String key, String regionName,
            String areaCode, String contentTypeId, String typeLabel) {
        DaejeonCollectProperties.Tour tour = properties.getTour();
        int rows = Math.max(1, tour.getPerType());
        int maxPages = Math.max(1, tour.getMaxPages());
        int wantImages = Math.max(1, tour.getPreferImageCount());
        List<Map<String, Object>> all = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();

        for (int page = 1; page <= maxPages; page++) {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("numOfRows", rows);
            params.put("pageNo", page);
            params.put("MobileOS", "ETC");
            params.put("MobileApp", "KPRCDaejeon");
            params.put("_type", "json");
            params.put("arrange", "A");
            params.put("keyword", searchKeywordFor(regionName));
            params.put("contentTypeId", contentTypeId);
            // areaCode를 같이 넣으면 대전 등이 totalCount=0이 되므로 키워드만 쓰고 주소로 지역 판별
            JsonNode root = PublicDataHttp.getJson(client, mapper, tour.getBaseUrl(), tour.getListOperation(), key, params);
            List<Map<String, Object>> batch = mapItems(PublicDataHttp.items(root), regionName, typeLabel, false);
            if (batch.isEmpty()) {
                break;
            }
            int accepted = 0;
            for (Map<String, Object> row : batch) {
                String id = String.valueOf(row.getOrDefault("id", ""));
                if (id.isEmpty() || !seen.add(id)) {
                    continue;
                }
                String address = String.valueOf(row.getOrDefault("address", ""));
                if (!matchesRegion(address, regionName)) {
                    continue;
                }
                all.add(row);
                accepted++;
            }
            if (countWithImage(all) >= wantImages) {
                break;
            }
            // 키워드 검색은 타 지역이 섞일 수 있어, 원배치가 짧을 때만 중단
            if (batch.size() < rows && accepted == 0) {
                break;
            }
            if (batch.size() < rows) {
                break;
            }
        }
        return prioritizeType1Photos(all);
    }

    private static String searchKeywordFor(String regionName) {
        return switch (regionName) {
            case "충북" -> "충청북도";
            case "충남" -> "충청남도";
            default -> regionName;
        };
    }

    private static boolean matchesRegion(String address, String regionName) {
        if (address == null) {
            return false;
        }
        return switch (regionName) {
            case "대전" -> address.contains("대전");
            case "세종" -> address.contains("세종");
            case "충북" -> address.contains("충북") || address.contains("충청북도");
            case "충남" -> address.contains("충남") || address.contains("충청남도");
            default -> !address.isBlank();
        };
    }

    private List<Map<String, Object>> fetchFestivals(RestClient client, String key, String regionName, String areaCode) {
        DaejeonCollectProperties.Tour tour = properties.getTour();
        String today = LocalDate.now(KST).format(DAY);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("numOfRows", tour.getFestivalRows());
        params.put("pageNo", 1);
        params.put("MobileOS", "ETC");
        params.put("MobileApp", "KPRCDaejeon");
        params.put("_type", "json");
        params.put("arrange", "A");
        params.put("areaCode", areaCode);
        params.put("eventStartDate", today);
        JsonNode root = PublicDataHttp.getJson(client, mapper, tour.getBaseUrl(), tour.getFestivalOperation(), key, params);
        return prioritizeType1Photos(mapItems(PublicDataHttp.items(root), regionName, "축제", true));
    }

    private static long countWithImage(List<Map<String, Object>> rows) {
        return rows.stream().filter(TourApiClient::hasType1Image).count();
    }

    private static boolean hasType1Image(Map<String, Object> row) {
        Object image = row.get("image");
        return image instanceof String s && !s.isBlank();
    }

    /** 공공누리 1유형 사진이 있는 카드를 앞에 두어 목록·상세에서 실사진이 먼저 보이게 한다. */
    private static List<Map<String, Object>> prioritizeType1Photos(List<Map<String, Object>> rows) {
        List<Map<String, Object>> sorted = new ArrayList<>(rows);
        sorted.sort(Comparator.comparing((Map<String, Object> row) -> !hasType1Image(row)));
        return sorted;
    }

    private List<Map<String, Object>> mapItems(JsonNode items, String regionName, String typeLabel, boolean festival) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (items.isArray()) {
            for (JsonNode x : items) {
                Map<String, Object> row = toCard(x, regionName, typeLabel, festival);
                if (row != null) {
                    out.add(row);
                }
            }
        } else if (items.isObject() && !items.isEmpty()) {
            Map<String, Object> row = toCard(items, regionName, typeLabel, festival);
            if (row != null) {
                out.add(row);
            }
        }
        return out;
    }

    private Map<String, Object> toCard(JsonNode x, String regionName, String typeLabel, boolean festival) {
        String title = PublicDataHttp.text(x, "title");
        String contentId = PublicDataHttp.text(x, "contentid");
        if (title.isEmpty() || contentId.isEmpty()) {
            return null;
        }

        String start = normalizeDay(PublicDataHttp.text(x, "eventstartdate"));
        String end = normalizeDay(PublicDataHttp.text(x, "eventenddate"));
        if (festival) {
            String today = LocalDate.now(KST).toString();
            String close = !end.isEmpty() ? end : start;
            if (close.isEmpty() || close.compareTo(today) < 0) {
                return null;
            }
        }

        String address = firstNonBlank(PublicDataHttp.text(x, "addr1"), PublicDataHttp.text(x, "addr2")).trim();
        String image = "";
        String imageLicense = "";
        String rawImg = PublicDataHttp.text(x, "firstimage").trim();
        String lic = PublicDataHttp.text(x, "cpyrhtDivCd").trim().toLowerCase(Locale.ROOT);
        // 공공누리 제1유형만 카드 사진으로 사용(제3유형 등 변경금지 제외)
        if (rawImg.startsWith("http") && ("type1".equals(lic) || "1".equals(lic))) {
            image = rawImg.replaceFirst("^http://", "https://");
            imageLicense = "공공누리 제1유형";
        }

        Map<String, Object> card = new LinkedHashMap<>();
        card.put("id", (festival ? "tourfest-" : "tour-") + contentId);
        card.put("title", title);
        card.put("region", regionName);
        card.put("district", districtOf(address, regionName));
        card.put("category", typeLabel);
        card.put("type", typeLabel);
        card.put("address", address);
        card.put("tel", PublicDataHttp.text(x, "tel"));
        card.put("image", image);
        card.put("imageLicense", imageLicense);
        card.put("mapx", PublicDataHttp.text(x, "mapx"));
        card.put("mapy", PublicDataHttp.text(x, "mapy"));
        card.put("url", "https://korean.visitkorea.or.kr/search/search_list.do?keyword="
                + URLEncoder.encode(title, StandardCharsets.UTF_8));
        card.put("overview", "");
        if (festival) {
            card.put("startDate", start);
            card.put("endDate", end.isEmpty() ? start : end);
            card.put("eventStartDate", start.replace("-", ""));
            card.put("eventEndDate", (end.isEmpty() ? start : end).replace("-", ""));
            card.put("venue", address);
            card.put("kind", "events");
        } else {
            card.put("kind", "tour");
        }
        card.put("source", "한국관광공사 관광정보(공공데이터포털)");
        return card;
    }

    private static String normalizeDay(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() < 8) {
            return "";
        }
        return digits.substring(0, 4) + "-" + digits.substring(4, 6) + "-" + digits.substring(6, 8);
    }

    private static String districtOf(String address, String region) {
        if (address == null || address.isBlank()) {
            return region;
        }
        Matcher m = DISTRICT.matcher(address);
        if (m.find()) {
            return m.group(1);
        }
        return region;
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : (b == null ? "" : b);
    }
}
