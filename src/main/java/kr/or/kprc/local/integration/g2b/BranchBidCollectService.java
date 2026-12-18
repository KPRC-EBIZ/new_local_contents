package kr.or.kprc.local.integration.g2b;

import java.util.LinkedHashMap;
import java.util.Map;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 지회별 나라장터 입찰을 조회해 스냅샷으로 저장한다. */
@Service
public class BranchBidCollectService {

    private static final Logger log = LoggerFactory.getLogger(BranchBidCollectService.class);

    private final BranchBidCollectProperties properties;
    private final BranchG2bBidClient client;
    private final SnapshotStore snapshots;

    /** 설정·나라장터 클라이언트·저장소를 받는다. */
    public BranchBidCollectService(BranchBidCollectProperties properties, BranchG2bBidClient client,
            SnapshotStore snapshots) {
        this.properties = properties;
        this.client = client;
        this.snapshots = snapshots;
    }

    /** 지회 입찰 스냅샷 상대 경로({지회}/bids.json). */
    public static String bidsPath(String branchId) {
        return branchId + "/bids.json";
    }

    /** 등록된 모든 지회를 순서대로 수집한다. */
    public synchronized Map<String, Object> collectAll() {
        Map<String, Object> out = new LinkedHashMap<>();
        for (String id : BranchBidCatalog.BRANCHES.keySet()) {
            out.put(id, collect(id));
        }
        return out;
    }

    /** 한 지회 입찰을 수집한다. 미등록·비활성·키 없음이면 상태만 반환. */
    public synchronized Map<String, Object> collect(String branchId) {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("branch", branchId);
        if (!BranchBidCatalog.BRANCHES.containsKey(branchId)) {
            meta.put("status", "UNKNOWN_BRANCH");
            return meta;
        }
        BranchBidCollectProperties.Branch cfg = properties.getBranches()
                .getOrDefault(branchId, new BranchBidCollectProperties.Branch());
        if (!cfg.isEnabled()) {
            meta.put("status", "DISABLED");
            return meta;
        }
        String key = resolveKey(cfg);
        if (!StringUtils.hasText(key)) {
            meta.put("status", "SKIPPED_NO_KEY");
            meta.put("message", "service-key / kprc.collect.shared-service-key / DATA_GO_KR_KEY 미설정");
            log.info("{} 입찰 수집 생략: 인증키 없음", branchId);
            return meta;
        }
        try {
            Map<String, Object> block = client.fetchBidBlock(branchId, key);
            snapshots.write(bidsPath(branchId), block);
            Object items = block.get("items");
            int n = items instanceof java.util.Collection<?> c ? c.size() : 0;
            meta.put("status", "OK");
            meta.put("count", n);
            meta.put("updatedAt", block.get("updatedAt"));
            log.info("{} 입찰 스냅샷 저장: {}건", branchId, n);
        } catch (Exception ex) {
            meta.put("status", "FAILED");
            meta.put("error", "upstream_failed");
            log.warn("{} 입찰 API 수집 실패(직전 스냅샷 유지)", branchId, ex);
        }
        return meta;
    }

    private String resolveKey(BranchBidCollectProperties.Branch cfg) {
        if (StringUtils.hasText(cfg.getServiceKey())) {
            return cfg.getServiceKey().trim();
        }
        if (StringUtils.hasText(properties.getSharedServiceKey())) {
            return properties.getSharedServiceKey().trim();
        }
        String env = System.getenv("DATA_GO_KR_KEY");
        return env == null ? "" : env.trim();
    }
}
