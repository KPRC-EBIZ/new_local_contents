package kr.or.kprc.local.common.web;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 서블릿 경로를 shell 템플릿의 route 키로 바꾼다. 형식이 아니면 null. */
public final class ShellRoutes {

    /** 지사 화면 id */
    private static final Set<String> BRANCHES = Set.of("busan", "daejeon", "daegu", "gwangju");
    /** 품목·구간 id에 허용하는 문자 */
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9_-]+");
    /** 지사 하위 섹션. 소문자만 */
    private static final Pattern SECTION = Pattern.compile("[a-z]+");

    private ShellRoutes() {
    }

    /** 경로별 route 키. 끝 슬래시는 제거하고, 토큰이 틀리면 null. */
    public static String toRouteKey(String servletPath) {
        String path = servletPath == null || servletPath.isBlank() ? "/" : servletPath;
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        if ("/".equals(path) || "/home".equals(path)) {
            return "home";
        }
        if ("/prices".equals(path)) {
            return "prices";
        }
        // 가격 추이. id가 토큰이면 test-{id}
        if (path.startsWith("/prices/trend/")) {
            String id = path.substring("/prices/trend/".length());
            return TOKEN.matcher(id).matches() ? "test-" + id : null;
        }
        // 지역·생활·광고·시황은 경로 이름이 곧 키
        if ("/regional".equals(path) || "/living".equals(path) || "/ads".equals(path) || "/market".equals(path)) {
            return path.substring(1);
        }
        if ("/notices".equals(path)) {
            return "notice";
        }
        // 공지 상세. 숫자 id만 notice-{id}
        if (path.startsWith("/notices/")) {
            String id = path.substring("/notices/".length());
            return id.matches("\\d+") ? "notice-" + id : null;
        }
        if ("/bids".equals(path)) {
            return "bids";
        }
        // 지사 입찰. 등록된 지사만 bids-{지사}
        if (path.startsWith("/bids/")) {
            String branch = path.substring("/bids/".length());
            return BRANCHES.contains(branch) ? "bids-" + branch : null;
        }
        if ("/analysis".equals(path)) {
            return "analysis";
        }
        // 분석 상세. analysis-{품목} 또는 analysis-{품목}-{구간}
        if (path.startsWith("/analysis/")) {
            String rest = path.substring("/analysis/".length());
            String[] parts = rest.split("/", 2);
            if (!TOKEN.matcher(parts[0]).matches()) {
                return null;
            }
            if (parts.length == 1) {
                return "analysis-" + parts[0];
            }
            return TOKEN.matcher(parts[1]).matches() ? "analysis-" + parts[0] + "-" + parts[1] : null;
        }
        // 지사 홈, 또는 지사-{섹션}
        if (path.startsWith("/branches/")) {
            String rest = path.substring("/branches/".length());
            String[] parts = rest.split("/", 2);
            if (!BRANCHES.contains(parts[0])) {
                return null;
            }
            if (parts.length == 1) {
                return parts[0];
            }
            return SECTION.matcher(parts[1]).matches() ? parts[0] + "-" + parts[1] : null;
        }
        return null;
    }

    /** route 키가 지사 id로 시작하면 그 id. 아니면 null. */
    public static String branchId(String routeKey) {
        if (routeKey == null) {
            return null;
        }
        Matcher matcher = Pattern.compile("^(busan|daejeon|daegu|gwangju)").matcher(routeKey);
        return matcher.find() ? matcher.group(1) : null;
    }
}
