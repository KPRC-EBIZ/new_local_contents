package kr.or.kprc.local.branch.web;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PendingUrlCatalog {

    public List<PendingUrl> links() {
        return List.of(
                new PendingUrl("busan-partner-url", "URL 연동 전", "#partners .pmore"),
                new PendingUrl("daejeon-live", "URL 연결 전", "#lc-region-news a, #lc-region-bids a"),
                new PendingUrl("daejeon-source", "URL 연결 전", ".rc-data-row a, .rg-fact a, a.rg-event-source")
        );
    }

    public record PendingUrl(String key, String message, String selector) {
    }
}
