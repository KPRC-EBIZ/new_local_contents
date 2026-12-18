package kr.or.kprc.local.integration.news;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import tools.jackson.databind.JsonNode;

/** 네이버 뉴스 검색으로 부산권 지역뉴스를 모아 스냅샷에 저장한다. */
@Service
public class NaverNewsCollectService {

    /** 부산 지역뉴스 스냅샷 경로. */
    public static final String PATH = "busan/news.json";

    private static final Logger log = LoggerFactory.getLogger(NaverNewsCollectService.class);
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    /** 스냅샷에 남기는 최대 기사 수. */
    private static final int SHOW = 9;

    private final NaverNewsProperties properties;
    private final NaverNewsClient client;
    private final SnapshotStore snapshots;

    /** 설정·뉴스 클라이언트·저장소를 받는다. */
    public NaverNewsCollectService(NaverNewsProperties properties, NaverNewsClient client, SnapshotStore snapshots) {
        this.properties = properties;
        this.client = client;
        this.snapshots = snapshots;
    }

    /** 검색어별 최근 기사를 모아 상위 9건을 저장한다. 결과가 없으면 직전 스냅샷을 유지. */
    public synchronized Map<String, Object> collect() {
        if (!properties.isEnabled()) {
            return Map.of("status", "DISABLED");
        }
        if (!StringUtils.hasText(properties.getClientId()) || !StringUtils.hasText(properties.getClientSecret())) {
            log.info("네이버 뉴스 수집 생략: Client ID 또는 Client Secret 없음");
            return Map.of("status", "SKIPPED_NO_KEY");
        }
        Instant now = Instant.now();
        List<Map<String, String>> items = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        List<String> errors = new ArrayList<>();
        for (String query : queries()) {
            try {
                JsonNode root = client.search(query);
                JsonNode rows = root.path("items");
                if (!rows.isArray()) {
                    errors.add(query);
                    continue;
                }
                for (JsonNode row : rows) {
                    String published = row.path("pubDate").asString("");
                    if (!NaverNewsItems.fresh(published, now)) {
                        continue;
                    }
                    String url = firstUrl(row);
                    if (!seen.add(url)) {
                        continue;
                    }
                    Map<String, String> item = new LinkedHashMap<>();
                    item.put("query", NaverNewsItems.label(query));
                    item.put("title", NaverNewsItems.plain(row.path("title").asString("")));
                    item.put("url", url);
                    item.put("published", published);
                    items.add(item);
                }
            } catch (Exception ex) {
                errors.add(query);
                log.warn("네이버 뉴스 조회 실패: {}", query, ex);
            }
        }
        if (items.isEmpty()) {
            log.warn("네이버 뉴스 수집 결과 없음. 직전 스냅샷 유지");
            return Map.of("status", "FAILED", "errors", errors);
        }
        if (items.size() > SHOW) {
            items = new ArrayList<>(items.subList(0, SHOW));
        }
        Map<String, Object> snap = new LinkedHashMap<>();
        snap.put("version", 1);
        snap.put("branch", "busan");
        snap.put("source", "NAVER API HUB 뉴스 검색");
        snap.put("updatedAt", ZonedDateTime.now(KST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        snap.put("items", items);
        if (!errors.isEmpty()) {
            snap.put("partial", errors);
        }
        try {
            snapshots.write(PATH, snap);
        } catch (Exception ex) {
            log.warn("네이버 뉴스 스냅샷 저장 실패", ex);
            return Map.of("status", "FAILED");
        }
        log.info("부산 지역뉴스 스냅샷 저장: {}건", items.size());
        return Map.of("status", "OK", "count", items.size());
    }

    private List<String> queries() {
        List<String> out = new ArrayList<>();
        for (String part : properties.getQueries().split(",")) {
            String q = part.trim();
            if (!q.isEmpty()) {
                out.add(q);
            }
        }
        return out;
    }

    private static String firstUrl(JsonNode row) {
        String original = row.path("originallink").asString("");
        if (!original.isBlank()) {
            return original;
        }
        return row.path("link").asString("");
    }
}
