package kr.or.kprc.local.integration.daejeon;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 대전 입찰·관광 수집을 수동으로 돌리는 내부 API. */
@RestController
@RequestMapping("/internal/daejeon")
public class DaejeonCollectController {

    private final DaejeonCollectService collectService;

    /** 수동 수집에 쓸 서비스를 받는다. */
    public DaejeonCollectController(DaejeonCollectService collectService) {
        this.collectService = collectService;
    }

    @PostMapping("/collect")
    /** 수집을 실행하고 메타를 반환한다. */
    public ResponseEntity<Map<String, Object>> collect() {
        return ResponseEntity.ok(collectService.collect());
    }
}
