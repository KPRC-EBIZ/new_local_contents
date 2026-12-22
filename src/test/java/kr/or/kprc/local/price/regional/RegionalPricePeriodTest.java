package kr.or.kprc.local.price.regional;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class RegionalPricePeriodTest {

    @Test
    void splitsLegacyAndPublishedAroundOctober2026() {
        RegionalPricePeriod period = RegionalPricePeriod.endingAt(202612);

        assertThat(period.from()).isEqualTo(YearMonth.of(2024, 1));
        assertThat(period.to()).isEqualTo(YearMonth.of(2026, 12));
        assertThat(period.hasPublished()).isTrue();
        assertThat(period.publishedFromStamp()).isEqualTo(202611);
        assertThat(period.publishedToStamp()).isEqualTo(202612);
        assertThat(period.hasLegacy()).isTrue();
        assertThat(period.legacyFromYm()).isEqualTo("202401");
        assertThat(period.legacyToYm()).isEqualTo("202610");
    }

    @Test
    void windowMovesWhenLatestMonthBecomesJanuary2027() {
        RegionalPricePeriod period = RegionalPricePeriod.endingAt(202701);

        assertThat(period.from()).isEqualTo(YearMonth.of(2024, 2));
        assertThat(period.to()).isEqualTo(YearMonth.of(2027, 1));
        assertThat(period.publishedFromStamp()).isEqualTo(202611);
        assertThat(period.publishedToStamp()).isEqualTo(202701);
        assertThat(period.legacyFromYm()).isEqualTo("202402");
        assertThat(period.legacyToYm()).isEqualTo("202610");
    }

    @Test
    void skipsLegacyWhenWindowStartsAfterLegacyEnd() {
        RegionalPricePeriod period = RegionalPricePeriod.endingAt(202912);

        assertThat(period.from()).isEqualTo(YearMonth.of(2027, 1));
        assertThat(period.hasLegacy()).isFalse();
        assertThat(period.hasPublished()).isTrue();
        assertThat(period.publishedFromStamp()).isEqualTo(202701);
        assertThat(period.publishedToStamp()).isEqualTo(202912);
    }
}
