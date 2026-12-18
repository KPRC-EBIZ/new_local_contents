package kr.or.kprc.local.price.regional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/** 최신 월부터 36개월. 2026.10까지는 구 발행, 2026.11부터는 신규 마감. */
record RegionalPricePeriod(
        YearMonth from,
        YearMonth to,
        YearMonth publishedFrom,
        YearMonth publishedTo,
        YearMonth legacyFrom,
        YearMonth legacyTo) {

    /** 구 발행 조회에 쓰는 yyyyMM */
    private static final DateTimeFormatter YM = DateTimeFormatter.ofPattern("yyyyMM");
    /** 구 발행 마지막 월 */
    private static final YearMonth LEGACY_LAST = YearMonth.of(2026, 10);
    /** 신규 마감 시작 월 */
    private static final YearMonth PUBLISHED_FIRST = YearMonth.of(2026, 11);
    /** 최신 월을 포함한 조회 개월 수 */
    private static final int MONTHS = 36;

    /** YYYYMM 최신 월 기준 36개월을 구 발행·신규 마감으로 나눈다. */
    static RegionalPricePeriod endingAt(int yearMonth) {
        YearMonth to = YearMonth.of(yearMonth / 100, yearMonth % 100);
        YearMonth from = to.minusMonths(MONTHS - 1L);
        YearMonth publishedFrom = max(from, PUBLISHED_FIRST);
        YearMonth publishedTo = to;
        YearMonth legacyFrom = from;
        YearMonth legacyTo = min(to, LEGACY_LAST);
        return new RegionalPricePeriod(from, to, publishedFrom, publishedTo, legacyFrom, legacyTo);
    }

    /** 신규 마감 구간이 비어 있지 않으면 true */
    boolean hasPublished() {
        return !publishedFrom.isAfter(publishedTo);
    }

    /** 구 발행 구간이 비어 있지 않으면 true */
    boolean hasLegacy() {
        return !legacyFrom.isAfter(legacyTo);
    }

    /** 신규 구간 시작 YYYYMM */
    int publishedFromStamp() {
        return stamp(publishedFrom);
    }

    /** 신규 구간 끝 YYYYMM */
    int publishedToStamp() {
        return stamp(publishedTo);
    }

    /** 구 구간 시작 yyyyMM */
    String legacyFromYm() {
        return legacyFrom.format(YM);
    }

    /** 구 구간 끝 yyyyMM */
    String legacyToYm() {
        return legacyTo.format(YM);
    }

    /** YearMonth를 YYYYMM 정수로 */
    private static int stamp(YearMonth value) {
        return value.getYear() * 100 + value.getMonthValue();
    }

    private static YearMonth max(YearMonth a, YearMonth b) {
        return a.isAfter(b) ? a : b;
    }

    private static YearMonth min(YearMonth a, YearMonth b) {
        return a.isBefore(b) ? a : b;
    }
}
