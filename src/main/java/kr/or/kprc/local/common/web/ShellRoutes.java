package kr.or.kprc.local.common.web;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ShellRoutes {

    private static final Set<String> BRANCHES = Set.of("busan", "daejeon", "daegu", "gwangju");
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9_-]+");
    private static final Pattern SECTION = Pattern.compile("[a-z]+");

    private ShellRoutes() {
    }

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
        if (path.startsWith("/prices/trend/")) {
            String id = path.substring("/prices/trend/".length());
            return TOKEN.matcher(id).matches() ? "test-" + id : null;
        }
        if ("/regional".equals(path) || "/living".equals(path) || "/ads".equals(path) || "/market".equals(path)) {
            return path.substring(1);
        }
        if ("/notices".equals(path)) {
            return "notice";
        }
        if (path.startsWith("/notices/")) {
            String id = path.substring("/notices/".length());
            return id.matches("\\d+") ? "notice-" + id : null;
        }
        if ("/bids".equals(path)) {
            return "bids";
        }
        if (path.startsWith("/bids/")) {
            String branch = path.substring("/bids/".length());
            return BRANCHES.contains(branch) ? "bids-" + branch : null;
        }
        if ("/analysis".equals(path)) {
            return "analysis";
        }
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

    public static String branchId(String routeKey) {
        if (routeKey == null) {
            return null;
        }
        Matcher matcher = Pattern.compile("^(busan|daejeon|daegu|gwangju)").matcher(routeKey);
        return matcher.find() ? matcher.group(1) : null;
    }
}
