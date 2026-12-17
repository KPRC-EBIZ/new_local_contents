package kr.or.kprc.local.webdb;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class WebBoardMapping {

    /** WEB COMMON_POST.POST_CATEGORY_CD (2026.12 기준: BGN/DCC/DGB/GJL). */
    private static final Set<String> BRANCH_CODES = Set.of("BGN", "DCC", "DGB", "GJL");
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy.MM.dd");
    private static final Pattern IMG_SRC = Pattern.compile(
            "(?is)<img\\b[^>]*\\bsrc\\s*=\\s*(['\"])(.*?)\\1");

    private WebBoardMapping() {
    }

    static String branchCode(String categoryCd) {
        if (categoryCd == null || categoryCd.isBlank()) {
            return "";
        }
        String code = categoryCd.trim().toUpperCase(Locale.ROOT);
        return BRANCH_CODES.contains(code) ? code : "";
    }

    static String displayDate(LocalDate displayDt, Date createdDt) {
        if (displayDt != null) {
            return displayDt.format(DISPLAY);
        }
        if (createdDt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy.MM.dd").format(createdDt);
    }

    static String firstImageUrl(String html, String erpPublicUrl) {
        if (html == null || html.isBlank()) {
            return "";
        }
        Matcher matcher = IMG_SRC.matcher(html);
        if (!matcher.find()) {
            return "";
        }
        String src = matcher.group(2).trim();
        if (src.isEmpty()) {
            return "";
        }
        if (src.startsWith("http://") || src.startsWith("https://")) {
            return src;
        }
        if (src.startsWith("/")) {
            if (erpPublicUrl == null || erpPublicUrl.isBlank()) {
                return src;
            }
            return erpPublicUrl + src;
        }
        return src;
    }

    static boolean hasTitle(String title) {
        return title != null && !title.isBlank();
    }
}
