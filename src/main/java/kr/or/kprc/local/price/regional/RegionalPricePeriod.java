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

    private static final DateTimeFormatter YM = DateTimeFormatter.ofPattern("yyyyMM");
    private static final YearMonth LEGACY_LAST = YearMonth.of(2026, 10);
    private static final YearMonth PUBLISHED_FIRST = YearMonth.of(2026, 11);
    private static final int MONTHS = 36;

    static RegionalPricePeriod endingAt(int yearMonth) {
        YearMonth to = YearMonth.of(yearMonth / 100, yearMonth % 100);
        YearMonth from = to.minusMonths(MONTHS - 1L);
        YearMonth publishedFrom = max(from, PUBLISHED_FIRST);
        YearMonth publishedTo = to;
        YearMonth legacyFrom = from;
        YearMonth legacyTo = min(to, LEGACY_LAST);
        return new RegionalPricePeriod(from, to, publishedFrom, publishedTo, legacyFrom, legacyTo);
    }

    boolean hasPublished() {
        return !publishedFrom.isAfter(publishedTo);
    }

    boolean hasLegacy() {
        return !legacyFrom.isAfter(legacyTo);
    }

    int publishedFromStamp() {
        return stamp(publishedFrom);
    }

    int publishedToStamp() {
        return stamp(publishedTo);
    }

    String legacyFromYm() {
        return legacyFrom.format(YM);
    }

    String legacyToYm() {
        return legacyTo.format(YM);
    }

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
