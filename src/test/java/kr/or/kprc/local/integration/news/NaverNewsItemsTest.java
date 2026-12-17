package kr.or.kprc.local.integration.news;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.Test;

class NaverNewsItemsTest {

    @Test
    void plainStripsSearchHighlight() {
        assertThat(NaverNewsItems.plain("부산 <b>산업</b> 단지"))
                .isEqualTo("부산 산업 단지");
        assertThat(NaverNewsItems.plain("A &amp; B")).isEqualTo("A & B");
    }

    @Test
    void freshDropsArticlesOlderThan21Days() {
        Instant now = ZonedDateTime.of(2026, 12, 17, 9, 0, 0, 0, ZoneId.of("Asia/Seoul")).toInstant();
        String recent = DateTimeFormatter.RFC_1123_DATE_TIME.format(
                ZonedDateTime.of(2026, 12, 16, 9, 0, 0, 0, ZoneId.of("Asia/Seoul")));
        String old = DateTimeFormatter.RFC_1123_DATE_TIME.format(
                ZonedDateTime.of(2026, 11, 1, 9, 0, 0, 0, ZoneId.of("Asia/Seoul")));
        assertThat(NaverNewsItems.fresh(recent, now)).isTrue();
        assertThat(NaverNewsItems.fresh(old, now)).isFalse();
    }
}
