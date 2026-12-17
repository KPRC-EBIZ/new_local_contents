package kr.or.kprc.local.integration.g2b;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/bids")
public class BranchBidCollectController {

    private final BranchBidCollectService collectService;

    public BranchBidCollectController(BranchBidCollectService collectService) {
        this.collectService = collectService;
    }

    @PostMapping("/collect")
    public ResponseEntity<Map<String, Object>> collectAll() {
        return ResponseEntity.ok(collectService.collectAll());
    }

    @PostMapping("/collect/{branchId}")
    public ResponseEntity<Map<String, Object>> collectOne(@PathVariable String branchId) {
        if (!BranchBidCatalog.BRANCHES.containsKey(branchId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(collectService.collect(branchId));
    }
}
