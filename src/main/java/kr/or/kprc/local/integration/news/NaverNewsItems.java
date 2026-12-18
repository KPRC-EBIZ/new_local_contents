package kr.or.kprc.local.integration.news;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** 뉴스 제목의 검색 강조 태그를 벗기고, 보관 21일이 지난 기사를 거른다. */
public final class NaverNewsItems {

    /** 이 일수보다 오래된 기사는 버린다. */
    static final int KEEP_DAYS = 21;

    private NaverNewsItems() {
    }

    /** 제목의 HTML 강조 태그와 엔티티를 제거한다. */
    public static String plain(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String text = raw.replaceAll("(?i)<[^>]+>", "");
        return text.replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .trim();
    }

    /** 발행일이 보관 기간 안이면 true. 날짜가 없거나 파싱에 실패하면 통과. */
    public static boolean fresh(String pubDate, Instant now) {
        if (pubDate == null || pubDate.isBlank()) {
            return true;
        }
        try {
            Instant published = ZonedDateTime.parse(pubDate.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
            return !published.isBefore(now.minus(Duration.ofDays(KEEP_DAYS)));
        } catch (DateTimeParseException ex) {
            return true;
        }
    }

    /** 배지 칸(약 4글자)에 맞춘 지역명. */
    public static String label(String query) {
        if (query == null) {
            return "뉴스";
        }
        String q = query.trim();
        if (q.startsWith("부산")) {
            return "부산";
        }
        if (q.startsWith("울산")) {
            return "울산";
        }
        if (q.startsWith("경남")) {
            return "경남";
        }
        return "뉴스";
    }
}
