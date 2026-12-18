package kr.or.kprc.local.integration.g2b;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 지회 입찰 수집을 수동으로 돌리는 내부 API. */
@RestController
@RequestMapping("/internal/bids")
public class BranchBidCollectController {

    private final BranchBidCollectService collectService;

    /** 수동 수집에 쓸 서비스를 받는다. */
    public BranchBidCollectController(BranchBidCollectService collectService) {
        this.collectService = collectService;
    }

    @PostMapping("/collect")
    /** 등록된 모든 지회를 수집한다. */
    public ResponseEntity<Map<String, Object>> collectAll() {
        return ResponseEntity.ok(collectService.collectAll());
    }

    @PostMapping("/collect/{branchId}")
    /** 한 지회만 수집한다. 알 수 없는 id는 404. */
    public ResponseEntity<Map<String, Object>> collectOne(@PathVariable String branchId) {
        if (!BranchBidCatalog.BRANCHES.containsKey(branchId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(collectService.collect(branchId));
    }
}
