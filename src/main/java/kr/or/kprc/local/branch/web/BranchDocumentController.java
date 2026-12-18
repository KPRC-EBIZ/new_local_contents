package kr.or.kprc.local.branch.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.servlet.http.HttpServletRequest;
import kr.or.kprc.local.integration.cpi.KosisCpiCollectService;
import kr.or.kprc.local.integration.daejeon.DaejeonCollectService;
import kr.or.kprc.local.integration.news.NaverNewsCollectService;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** 지회 원본 HTML을 읽어 스냅샷과 스크립트를 끼워 넣고 내려준다. */
@Controller
public class BranchDocumentController {

    /** 지원하는 지회 id. */
    private static final Set<String> BRANCHES = Set.of("busan", "daejeon", "daegu", "gwangju");
    /** 원본 HTML의 head 시작 태그. 스크립트를 그 뒤에 넣는다. */
    private static final Pattern HEAD = Pattern.compile("<head[^>]*>", Pattern.CASE_INSENSITIVE);
    /** 원본에 박힌 입찰 JSON 스크립트 블록. */
    private static final Pattern BID_BLOCK = Pattern.compile(
            "<script\\s+type=\"application/json\"\\s+id=\"kprc-bids\">[\\s\\S]*?</script>",
            Pattern.CASE_INSENSITIVE);

    /** 지회·스냅샷 시각이 같으면 만든 HTML을 재사용한다. */
    private final Map<String, CachedDoc> cache = new ConcurrentHashMap<>();
    /** API 자리표시 모달 HTML. */
    private final String modalHtml;
    private final BranchPendingFeed feed;
    private final SnapshotStore snapshots;

    /** 모달 HTML을 읽고 피드·스냅샷 저장소를 받는다. */
    public BranchDocumentController(BranchPendingFeed feed, SnapshotStore snapshots) throws IOException {
        this.feed = feed;
        this.snapshots = snapshots;
        this.modalHtml = StreamUtils.copyToString(
                new ClassPathResource("templates/api-placeholder-modal.html").getInputStream(),
                StandardCharsets.UTF_8);
    }

    /**
     * 통합 홈 입찰정보 탭용. 지회 페이지의 #kprc-bids와 동일한 JSON을 반환한다.
     * 대전은 수집 스냅샷 우선, 없으면 원본 HTML에 내장된 블록을 사용한다.
     */
    @GetMapping(value = "/branch-bids/{branchId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> bids(@PathVariable String branchId) {
        if (!BRANCHES.contains(branchId)) {
            return ResponseEntity.notFound().build();
        }
        Optional<String> snap = snapshots.readRaw(branchId + "/bids.json");
        if (snap.isPresent()) {
            return noStoreJson(snap.get());
        }
        try {
            String html = StreamUtils.copyToString(
                    new ClassPathResource("branch/orig-" + branchId + ".html").getInputStream(),
                    StandardCharsets.UTF_8);
            Matcher m = BID_BLOCK.matcher(html);
            if (m.find()) {
                String block = m.group();
                int start = block.indexOf('>') + 1;
                int end = block.lastIndexOf("</");
                if (start > 0 && end > start) {
                    return noStoreJson(block.substring(start, end).replace("<\\/", "</"));
                }
            }
        } catch (IOException ignored) {
            // fall through to empty payload
        }
        return noStoreJson("{\"version\":1,\"branch\":\"" + branchId
                + "\",\"items\":[],\"updatedAt\":\"\",\"mode\":\"스냅샷 없음 · 수집 후 표시\"}");
    }

    /** 캐시하지 않는 JSON 응답. */
    private static ResponseEntity<String> noStoreJson(String body) {
        return ResponseEntity.ok()
                .header("Cache-Control", "no-store, no-cache, must-revalidate")
                .header("Pragma", "no-cache")
                .contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .body(body);
    }

    /** 지회 원본 HTML에 실시간 데이터를 넣어 반환한다. 캐시 키가 같으면 재사용한다. */
    @GetMapping("/branch-documents/{branchId}")
    public ResponseEntity<String> document(@PathVariable String branchId, HttpServletRequest request) {
        if (!BRANCHES.contains(branchId)) {
            return ResponseEntity.notFound().build();
        }
        String contextPath = request.getContextPath() == null ? "" : request.getContextPath();
        long bidStamp = snapshots.lastModified(branchId + "/bids.json").orElse(0L);
        long tourStamp = "daejeon".equals(branchId)
                ? snapshots.lastModified(DaejeonCollectService.TOUR_PATH).orElse(0L)
                : 0L;
        long newsStamp = "busan".equals(branchId)
                ? snapshots.lastModified(NaverNewsCollectService.PATH).orElse(0L)
                : 0L;
        long cpiStamp = "busan".equals(branchId)
                ? snapshots.lastModified(KosisCpiCollectService.PATH).orElse(0L)
                : 0L;
        long htmlStamp = htmlResourceStamp(branchId);
        String cacheKey = branchId + "|" + contextPath + "|" + bidStamp + "|" + tourStamp + "|"
                + newsStamp + "|" + cpiStamp + "|" + htmlStamp;
        String html = cache.compute(cacheKey, (key, prev) -> {
            if (prev != null) {
                return prev;
            }
            return new CachedDoc(load(branchId, contextPath));
        }).html();
        // drop stale keys for same branch
        cache.keySet().removeIf(k -> k.startsWith(branchId + "|") && !k.equals(cacheKey));
        return ResponseEntity.ok()
                .header("Cache-Control", "no-store, no-cache, must-revalidate")
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(html);
    }

    /** 원본 HTML에 입찰·뉴스·물가·관광 스냅샷과 연동 스크립트를 끼워 넣는다. */
    private String load(String branchId, String contextPath) {
        try {
            String html = StreamUtils.copyToString(
                    new ClassPathResource("branch/orig-" + branchId + ".html").getInputStream(),
                    StandardCharsets.UTF_8);
            String liveScript = "";
            html = injectKprcBids(html, branchId);
            html = wireBranchBidEndpoint(html, branchId, contextPath);
            Optional<String> bids = snapshots.readRaw(branchId + "/bids.json");
            liveScript += "<script>window.__KPRC_CTX=" + quoteJs(contextPath)
                    + ";window.__KPRC_BRANCH_ID__=" + quoteJs(branchId) + ";</script>";
            if (bids.isPresent()) {
                String json = bids.get().replace("</", "<\\/");
                liveScript += "<script>window.__KPRC_LIVE_BIDS__=" + json + ";</script>";
                if ("daejeon".equals(branchId)) {
                    liveScript += "<script>window.__KPRC_DAEJEON_BIDS__=window.__KPRC_LIVE_BIDS__;</script>";
                }
            }
            if ("busan".equals(branchId)) {
                Optional<String> news = snapshots.readRaw(NaverNewsCollectService.PATH);
                if (news.isPresent()) {
                    liveScript += "<script>window.__KPRC_BUSAN_NEWS__="
                            + news.get().replace("</", "<\\/") + ";</script>"
                            + "<script src=\"" + contextPath + "/js/busan-news-bind.js\"></script>";
                }
                Optional<String> cpi = snapshots.readRaw(KosisCpiCollectService.PATH);
                if (cpi.isPresent()) {
                    liveScript += "<script>window.__KPRC_BUSAN_CPI__="
                            + cpi.get().replace("</", "<\\/") + ";</script>"
                            + "<script src=\"" + contextPath + "/js/busan-cpi-bind.js\"></script>";
                }
            }
            if ("daejeon".equals(branchId)) {
                Optional<String> tour = snapshots.readRaw(DaejeonCollectService.TOUR_PATH);
                if (tour.isPresent()) {
                    liveScript += "<script>window.__KPRC_DAEJEON_TOUR__="
                            + tour.get().replace("</", "<\\/") + ";</script>"
                            + "<script src=\"" + contextPath + "/js/daejeon-tour-bind.js\"></script>";
                }
            }
            String head = "<script>window.__KPRC_BRANCH=" + feed.json()
                    + ";window.kprcTopicPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daejeonTopics;return !s||s.status!=='OK';};"
                    + "window.kprcDaejeonNewsPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daejeonNews;return !s||s.status!=='OK';};"
                    + "window.kprcDaejeonBidPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daejeonBids;return !s||s.status!=='OK';};"
                    + "window.kprcDaeguBidPending=function(){var s=window.__KPRC_BRANCH&&window.__KPRC_BRANCH.daeguBids;return !s||s.status!=='OK';};"
                    + "(function(){var o=window.fetch;if(!o)return;window.fetch=function(input,init){var url=typeof input==='string'?input:(input&&input.url)||'';"
                    + "var u=String(url);if(u.indexOf('/api/')>=0&&u.indexOf('/api/bids')<0){return Promise.reject(new Error('api-disabled'));}"
                    + "return o.apply(this,arguments);};})();</script>"
                    + liveScript;
            Matcher matcher = HEAD.matcher(html);
            if (matcher.find()) {
                html = html.substring(0, matcher.end()) + head + html.substring(matcher.end());
            } else {
                html = head + html;
            }
            String tail = modalHtml
                    + "<script src=\"" + contextPath + "/js/branch-pending.js\"></script>"
                    + "<script src=\"" + contextPath + "/js/api-placeholder.js\"></script>"
                    + "<script src=\"" + contextPath + "/js/branch-bids-bind.js\"></script>";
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

    /** 스냅샷 입찰 JSON으로 #kprc-bids 블록을 바꾸거나 본문 끝에 넣는다. */
    private String injectKprcBids(String html, String branchId) {
        Optional<String> raw = snapshots.readRaw(branchId + "/bids.json");
        if (raw.isEmpty()) {
            return html;
        }
        String block = "<script type=\"application/json\" id=\"kprc-bids\">"
                + raw.get().replace("</", "<\\/") + "</script>";
        if (BID_BLOCK.matcher(html).find()) {
            return BID_BLOCK.matcher(html).replaceFirst(Matcher.quoteReplacement(block));
        }
        int body = html.toLowerCase().lastIndexOf("</body>");
        if (body >= 0) {
            return html.substring(0, body) + block + html.substring(body);
        }
        return html + block;
    }

    /** 대구 BID_API_ENDPOINT·광주 bidHost·부산 스냅샷 URL을 협회 API로 연결. */
    private static String wireBranchBidEndpoint(String html, String branchId, String contextPath) {
        if ("daegu".equals(branchId)) {
            String endpoint = contextPath + "/branch-bids/daegu";
            String wired = "const BID_API_ENDPOINT = '" + endpoint.replace("'", "\\'") + "';";
            if (html.contains("const BID_API_ENDPOINT = '';")) {
                return html.replace("const BID_API_ENDPOINT = '';", wired);
            }
            return html.replaceFirst(
                    "const BID_API_ENDPOINT\\s*=\\s*'[^']*';",
                    Matcher.quoteReplacement(wired));
        }
        if ("gwangju".equals(branchId)) {
            String endpoint = contextPath + "/api/bids";
            return html.replace(
                    "function bidHost(){return location.protocol==='file:'?'http://127.0.0.1:8765/api/bids':'/api/bids'}",
                    "function bidHost(){return '" + endpoint.replace("'", "\\'") + "'}");
        }
        if ("busan".equals(branchId) && !html.contains("id=\"kprc-bids\"")) {
            // 부산 원본에 표준 블록이 없으면 빈 블록을 넣어 주입 지점을 확보
            int body = html.toLowerCase().lastIndexOf("</body>");
            String empty = "<script type=\"application/json\" id=\"kprc-bids\">"
                    + "{\"version\":1,\"branch\":\"busan\",\"items\":[]}</script>";
            if (body >= 0) {
                return html.substring(0, body) + empty + html.substring(body);
            }
            return html + empty;
        }
        return html;
    }

    /** JS 작은따옴표 문자열로 이스케이프한다. */
    private static String quoteJs(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    /** 원본 HTML 수정 시각. 캐시 키에 쓴다. 읽지 못하면 0. */
    private static long htmlResourceStamp(String branchId) {
        try {
            return new ClassPathResource("branch/orig-" + branchId + ".html").lastModified();
        } catch (IOException ex) {
            return 0L;
        }
    }

    /** 캐시에 넣는 HTML 한 건. */
    private record CachedDoc(String html) {
    }
}
