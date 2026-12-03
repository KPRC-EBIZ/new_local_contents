package kr.or.kprc.local.branch.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class BranchDocumentController {

    private static final Set<String> BRANCHES = Set.of("busan", "daejeon", "daegu", "gwangju");
    private static final Pattern HEAD = Pattern.compile("<head[^>]*>", Pattern.CASE_INSENSITIVE);
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final String modalHtml;
    private final BranchPendingFeed feed;

    public BranchDocumentController(BranchPendingFeed feed) throws IOException {
        this.feed = feed;
        this.modalHtml = StreamUtils.copyToString(
                new ClassPathResource("templates/api-placeholder-modal.html").getInputStream(),
                StandardCharsets.UTF_8);
    }

    @GetMapping("/branch-documents/{branchId}")
    public ResponseEntity<String> document(@PathVariable String branchId, HttpServletRequest request) throws IOException {
        if (!BRANCHES.contains(branchId)) {
            return ResponseEntity.notFound().build();
        }
        String contextPath = request.getContextPath() == null ? "" : request.getContextPath();
        String html = cache.computeIfAbsent(branchId + "|" + contextPath, key -> load(branchId, contextPath));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(html);
    }

    private String load(String branchId, String contextPath) {
        try {
            String html = StreamUtils.copyToString(
                    new ClassPathResource("branch/orig-" + branchId + ".html").getInputStream(),
                    StandardCharsets.UTF_8);
            String head = "<script>window.__KPRC_BRANCH=" + feed.json()
                    + ";window.kprcTopicPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daejeonTopics;return !s||s.status!=='OK';};"
                    + "window.kprcDaejeonNewsPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daejeonNews;return !s||s.status!=='OK';};"
                    + "window.kprcDaejeonBidPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daejeonBids;return !s||s.status!=='OK';};"
                    + "window.kprcDaeguBidPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daeguBids;return !s||s.status!=='OK';};"
                    + "(function(){var o=window.fetch;if(!o)return;window.fetch=function(input,init){var url=typeof input==='string'?input:(input&&input.url)||'';if(String(url).indexOf('/api/')>=0){return Promise.reject(new Error('api-disabled'));}return o.apply(this,arguments);};})();</script>";
            Matcher matcher = HEAD.matcher(html);
            if (matcher.find()) {
                html = html.substring(0, matcher.end()) + head + html.substring(matcher.end());
            } else {
                html = head + html;
            }
            String tail = modalHtml
                    + "<script src=\"" + contextPath + "/js/branch-pending.js\"></script>"
                    + "<script src=\"" + contextPath + "/js/api-placeholder.js\"></script>";
            int body = html.toLowerCase().lastIndexOf("</body>");
            if (body >= 0) {
                html = html.substring(0, body) + tail + html.substring(body);
            } else {
                html = html + tail;
            }
            return html;
        } catch (IOException ex) {
            throw new IllegalStateException("지회 원본 문서를 읽을 수 없습니다.", ex);
        }
    }
}
