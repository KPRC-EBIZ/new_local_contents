package kr.or.kprc.local.integration.cpi;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** KOSIS 품목성질별 소비자물가를 받아 화면용 스냅샷으로 저장한다. */
@Service
public class KosisCpiCollectService {

    /** 부산 물가 스냅샷 경로. */
    public static final String PATH = "busan/cpi.json";

    private static final Logger log = LoggerFactory.getLogger(KosisCpiCollectService.class);
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final KosisCpiProperties properties;
    private final KosisCpiClient client;
    private final SnapshotStore snapshots;
    private final ObjectMapper mapper;

    /** 설정·KOSIS 클라이언트·스냅샷 저장소를 받는다. */
    public KosisCpiCollectService(KosisCpiProperties properties, KosisCpiClient client,
            SnapshotStore snapshots, ObjectMapper mapper) {
        this.properties = properties;
        this.client = client;
        this.snapshots = snapshots;
        this.mapper = mapper;
    }

    /** 총지수만 골라 화면 뷰를 저장한다. 오류·빈 응답이면 직전 스냅샷을 유지. */
    public synchronized Map<String, Object> collect() {
        if (!properties.isEnabled()) {
            return Map.of("status", "DISABLED");
        }
        if (!StringUtils.hasText(properties.getApiKey()) && !StringUtils.hasText(properties.getListUrl())) {
            log.info("KOSIS 수집 생략: 인증키 또는 호출 주소 없음");
            return Map.of("status", "SKIPPED_NO_KEY");
        }
        try {
            JsonNode body = mapper.readTree(client.fetch());
            if (body.isObject() && (body.hasNonNull("err") || body.hasNonNull("errMsg"))) {
                log.warn("KOSIS 오류 응답. 직전 스냅샷 유지");
                return Map.of("status", "FAILED");
            }
            if (!body.isArray() || body.isEmpty()) {
                log.warn("KOSIS 통계 행 없음. 직전 스냅샷 유지");
                return Map.of("status", "FAILED");
            }
            List<KosisCpiView.Point> points = new ArrayList<>();
            String unit = "";
            for (JsonNode row : body) {
                if (!"00".equals(row.path("C2").asString("")) || !"T".equals(row.path("ITM_ID").asString(""))) {
                    continue;
                }
                if (unit.isEmpty()) {
                    unit = row.path("UNIT_NM").asString("");
                }
                points.add(new KosisCpiView.Point(
                        row.path("C1").asString(""),
                        row.path("PRD_DE").asString(""),
                        row.path("DT").asString("")));
            }
            Map<String, Object> view = KosisCpiView.build(points, unit);
            if (view == null) {
                log.warn("KOSIS 부산 총지수 없음. 직전 스냅샷 유지");
                return Map.of("status", "FAILED");
            }
            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("version", 1);
            snap.put("branch", "busan");
            snap.put("source", "KOSIS 품목성질별 소비자물가지수");
            snap.put("updatedAt", ZonedDateTime.now(KST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            snap.put("view", view);
            snapshots.write(PATH, snap);
            log.info("부산 소비자물가 스냅샷 저장: {}", view.get("period"));
            return Map.of("status", "OK", "period", view.get("period"));
        } catch (Exception ex) {
            log.warn("KOSIS 소비자물가 수집 실패. 직전 스냅샷 유지", ex);
            return Map.of("status", "FAILED");
        }
    }
}
