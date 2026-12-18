package kr.or.kprc.local.branch.web;

import java.util.List;
import org.springframework.stereotype.Component;

/** 아직 URL이 연결되지 않은 지회 화면 링크와 안내 문구. */
@Component
public class PendingUrlCatalog {

    /** 대기 중인 링크. */
    public List<PendingUrl> links() {
        return List.of(
                new PendingUrl("busan-partner-url", "URL 연동 전", "#partners .pmore"),
                new PendingUrl("daejeon-live", "URL 연결 전", "#lc-region-news a, #lc-region-bids a"),
                new PendingUrl("daejeon-source", "URL 연결 전", ".rc-data-row a, .rg-fact a, a.rg-event-source")
        );
    }

/** key는 식별자, message는 안내, selector는 대상 CSS. */
    public record PendingUrl(String key, String message, String selector) {
    }
}
