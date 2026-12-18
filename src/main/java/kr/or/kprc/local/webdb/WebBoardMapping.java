package kr.or.kprc.local.webdb;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** WEB DB 게시글을 화면용 지회 코드·날짜·이미지 주소로 바꾼다. */
final class WebBoardMapping {

    /** WEB COMMON_POST.POST_CATEGORY_CD (2026.12 기준: BGN/DCC/DGB/GJL). */
    private static final Set<String> BRANCH_CODES = Set.of("BGN", "DCC", "DGB", "GJL");
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy.MM.dd");
    /** 본문 HTML에서 첫 img의 src를 찾는다. */
    private static final Pattern IMG_SRC = Pattern.compile(
            "(?is)<img\\b[^>]*\\bsrc\\s*=\\s*(['\"])(.*?)\\1");

    /** 인스턴스를 만들지 않는다. */
    private WebBoardMapping() {
    }

    /** 게시 분류를 지회 코드로 바꾼다. 알려진 코드가 아니면 빈 문자열. */
    static String branchCode(String categoryCd) {
        if (categoryCd == null || categoryCd.isBlank()) {
            return "";
        }
        String code = categoryCd.trim().toUpperCase(Locale.ROOT);
        return BRANCH_CODES.contains(code) ? code : "";
    }

    /** 표시일을 우선하고, 없으면 작성일을 yyyy.MM.dd로 쓴다. */
    static String displayDate(LocalDate displayDt, Date createdDt) {
        if (displayDt != null) {
            return displayDt.format(DISPLAY);
        }
        if (createdDt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy.MM.dd").format(createdDt);
    }

    /** 본문 첫 img src. /로 시작하면 ERP 공개 주소를 앞에 붙인다. */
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

    /** 제목이 비어 있지 않은지. */
    static boolean hasTitle(String title) {
        return title != null && !title.isBlank();
    }
}
