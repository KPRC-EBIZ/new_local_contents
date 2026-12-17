package kr.or.kprc.local.integration.daejeon;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/daejeon")
public class DaejeonCollectController {

    private final DaejeonCollectService collectService;

    public DaejeonCollectController(DaejeonCollectService collectService) {
        this.collectService = collectService;
    }

    @PostMapping("/collect")
    public ResponseEntity<Map<String, Object>> collect() {
        return ResponseEntity.ok(collectService.collect());
    }
}
