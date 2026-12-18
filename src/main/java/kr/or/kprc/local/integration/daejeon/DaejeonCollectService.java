package kr.or.kprc.local.integration.daejeon;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import kr.or.kprc.local.integration.g2b.BranchBidCollectService;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 대전충청 입찰·관광을 한 번에 수집해 스냅샷으로 저장한다. */
@Service
public class DaejeonCollectService {

    /** 입찰 스냅샷 경로. */
    public static final String BIDS_PATH = "daejeon/bids.json";
    /** 관광(장소·축제) 스냅샷 경로. */
    public static final String TOUR_PATH = "daejeon/tour.json";
    /** 이번 수집 결과 메타 경로. */
    public static final String META_PATH = "daejeon/meta.json";

    private static final Logger log = LoggerFactory.getLogger(DaejeonCollectService.class);
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final DaejeonCollectProperties properties;
    private final BranchBidCollectService branchBids;
    private final TourApiClient tour;
    private final SnapshotStore snapshots;

    /** 설정·지회 입찰 수집·관광 클라이언트·저장소를 받는다. */
    public DaejeonCollectService(DaejeonCollectProperties properties, BranchBidCollectService branchBids,
            TourApiClient tour, SnapshotStore snapshots) {
        this.properties = properties;
        this.branchBids = branchBids;
        this.tour = tour;
        this.snapshots = snapshots;
    }

    /** 인증키가 있으면 입찰·관광을 수집하고, 실행 메타를 저장한다. */
    public synchronized Map<String, Object> collect() {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("runAt", ZonedDateTime.now(KST).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        meta.put("branch", "daejeon");

        String key = resolveKey();
        if (!StringUtils.hasText(key)) {
            meta.put("status", "SKIPPED_NO_KEY");
            meta.put("message", "DATA_GO_KR_KEY / kprc.daejeon.collect.service-key 미설정. 기존 스냅샷만 사용합니다.");
            log.info("대전 수집 생략: 공공데이터 인증키 없음");
            try {
                snapshots.write(META_PATH, meta);
            } catch (Exception ex) {
                log.warn("meta 저장 실패", ex);
            }
            return meta;
        }

        Map<String, Object> results = new LinkedHashMap<>();
        if (properties.getG2b().isEnabled()) {
            results.put("bids", branchBids.collect("daejeon"));
        } else {
            results.put("bids", Map.of("status", "DISABLED"));
        }

        if (properties.getTour().isEnabled()) {
            String tourKey = resolveTourKey(key);
            if (!StringUtils.hasText(tourKey)) {
                results.put("tour", Map.of("status", "SKIPPED_NO_KEY",
                        "message", "tour.service-key / 공통 service-key 없음"));
            } else {
                try {
                    Map<String, Object> snap = tour.fetchTourSnapshot(tourKey);
                    snapshots.write(TOUR_PATH, snap);
                    int places = sizeOf(snap.get("places"));
                    int festivals = sizeOf(snap.get("festivals"));
                    results.put("tour", Map.of("status", "OK", "places", places, "festivals", festivals));
                    log.info("대전 관광 스냅샷 저장: 장소 {} · 축제 {}", places, festivals);
                } catch (Exception ex) {
                    results.put("tour", Map.of("status", "FAILED", "error", "upstream_failed"));
                    log.warn("대전 TourAPI 수집 실패(직전 스냅샷 유지)", ex);
                }
            }
        } else {
            results.put("tour", Map.of("status", "DISABLED"));
        }

        meta.put("results", results);
        meta.put("status", "DONE");
        try {
            snapshots.write(META_PATH, meta);
        } catch (Exception ex) {
            log.warn("meta 저장 실패", ex);
        }
        return meta;
    }

    private String resolveKey() {
        if (StringUtils.hasText(properties.getServiceKey())) {
            return properties.getServiceKey().trim();
        }
        String env = System.getenv("DATA_GO_KR_KEY");
        return env == null ? "" : env.trim();
    }

    /** 국문 관광정보 전용 키 우선, 없으면 공통 키. */
    private String resolveTourKey(String sharedKey) {
        String tourKey = properties.getTour().getServiceKey();
        if (StringUtils.hasText(tourKey)) {
            return tourKey.trim();
        }
        return sharedKey;
    }

    private static int sizeOf(Object value) {
        return value instanceof java.util.Collection<?> c ? c.size() : 0;
    }
}
