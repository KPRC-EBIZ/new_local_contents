package kr.or.kprc.local.integration.g2b;

import java.util.Optional;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 광주전라 시안이 호출하는 /api/bids — 수집 스냅샷(gwangju/bids.json)을 그대로 반환. */
@RestController
public class GwangjuBidsApiController {

    private final SnapshotStore snapshots;

    /** 광주 입찰 스냅샷을 읽을 저장소를 받는다. */
    public GwangjuBidsApiController(SnapshotStore snapshots) {
        this.snapshots = snapshots;
    }

    @GetMapping(value = "/api/bids", produces = MediaType.APPLICATION_JSON_VALUE)
    /** 광주 입찰 스냅샷 JSON. 없으면 빈 items. */
    public ResponseEntity<String> bids() {
        Optional<String> snap = snapshots.readRaw(BranchBidCollectService.bidsPath("gwangju"));
        if (snap.isEmpty()) {
            return ResponseEntity.ok()
                    .header("Cache-Control", "no-store")
                    .contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                    .body("{\"items\":[],\"updated\":\"\",\"note\":\"수집 스냅샷 없음 · /internal/bids/collect/gwangju 실행 후 이용\"}");
        }
        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .body(snap.get());
    }
}
