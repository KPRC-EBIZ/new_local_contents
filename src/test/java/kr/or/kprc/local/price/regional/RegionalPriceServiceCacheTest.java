package kr.or.kprc.local.price.regional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Flat;
import kr.or.kprc.local.price.regional.RegionalPriceSheet.Option;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegionalPriceServiceCacheTest {

    @Mock
    RegionalPriceRepository prices;

    @Test
    void sheet_reusesCachedRowsOnSecondCall() {
        when(prices.categories()).thenReturn(List.of(new Option("M1", "공통자재")));
        when(prices.types("M1")).thenReturn(List.of(new Option("T1", "철근")));
        when(prices.latestMonth()).thenReturn(202611);
        when(prices.prices("M1", "T1")).thenReturn(List.of(
                new Flat("s", 2026, 11, 1, "p", "c", "이형철근", "업체", "D10", "D10", "ton", "1", "r", "부산", 1000L, null)));

        RegionalPriceService service = new RegionalPriceService(prices);
        RegionalPriceSheet first = service.sheet("M1", "T1", false);
        RegionalPriceSheet second = service.sheet("M1", "T1", false);

        assertThat(first.rows()).hasSize(1);
        assertThat(second.rows()).isEqualTo(first.rows());
        verify(prices, times(1)).prices(anyString(), anyString());
        verify(prices, times(1)).categories();
        verify(prices, times(1)).types(anyString());
    }

    @Test
    void listsOnly_skipsPriceQuery() {
        when(prices.categories()).thenReturn(List.of(new Option("M1", "공통자재")));
        when(prices.types("M1")).thenReturn(List.of(new Option("T1", "철근")));

        RegionalPriceService service = new RegionalPriceService(prices);
        RegionalPriceSheet sheet = service.sheet("M1", "T1", true);

        assertThat(sheet.rows()).isEmpty();
        verify(prices, times(0)).prices(anyString(), anyString());
    }

    @Test
    void clearCache_reloadsFromRepository() {
        when(prices.categories()).thenReturn(List.of(new Option("M1", "공통자재")));
        when(prices.types("M1")).thenReturn(List.of(new Option("T1", "철근")));
        when(prices.latestMonth()).thenReturn(202611);
        when(prices.prices("M1", "T1")).thenReturn(List.of(
                new Flat("s", 2026, 11, 1, "p", "c", "이형철근", "업체", "D10", "D10", "ton", "1", "r", "부산", 1000L, null)));

        RegionalPriceService service = new RegionalPriceService(prices);
        service.sheet("M1", "T1", false);
        service.clearCache();
        service.sheet("M1", "T1", false);

        verify(prices, times(2)).prices("M1", "T1");
        verify(prices, times(2)).categories();
        verify(prices, times(2)).latestMonth();
    }

    @Test
    void sheet_dropsRowsWhenLatestMonthMovesForward() {
        when(prices.categories()).thenReturn(List.of(new Option("M1", "공통자재")));
        when(prices.types("M1")).thenReturn(List.of(new Option("T1", "철근")));
        when(prices.prices("M1", "T1")).thenReturn(List.of(
                new Flat("s", 2026, 12, 1, "p", "c", "이형철근", "업체", "D10", "D10", "ton", "1", "r", "부산", 1000L, null)));
        when(prices.latestMonth()).thenReturn(202612, 202701);

        RegionalPriceService service = new RegionalPriceService(prices);
        assertThat(service.sheet("M1", "T1", false).rows()).hasSize(1);
        service.clearCache();
        assertThat(service.sheet("M1", "T1", false).rows()).isEmpty();
    }

    @Test
    void hiddenMainsAreDroppedAndOthersStay() {
        assertThat(RegionalPriceRepository.shownMain("10")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("11")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("12")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("13")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("14")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("16")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("17")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("18")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("19")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("20")).isTrue();
        assertThat(RegionalPriceRepository.shownMain("96")).isFalse();
        assertThat(RegionalPriceRepository.shownMain("97")).isFalse();
        assertThat(RegionalPriceRepository.shownMain(" 96 ")).isFalse();
    }

    @Test
    void sheet_excludedMainDoesNotReturnItsTypesOrPrices() {
        when(prices.categories()).thenReturn(List.of(
                new Option("10", "공통자재"),
                new Option("11", "토목자재")));
        when(prices.types("10")).thenReturn(List.of(new Option("T1", "철근")));
        when(prices.latestMonth()).thenReturn(202612);
        when(prices.prices("10", "T1")).thenReturn(List.of(
                new Flat("s", 2026, 12, 1, "p", "c", "이형철근", "업체", "D10", "D10", "ton", "1", "r", "부산", 1000L, null)));

        RegionalPriceSheet sheet = new RegionalPriceService(prices).sheet("96", "97010001", false);

        assertThat(sheet.mains()).extracting(Option::name)
                .containsExactly("공통자재", "토목자재")
                .doesNotContain("정부구매물자(물가자료하권)", "기획조사");
        assertThat(sheet.mainId()).isEqualTo("10");
        assertThat(sheet.mainName()).isEqualTo("공통자재");
        assertThat(sheet.types()).extracting(Option::id).containsExactly("T1");
        verify(prices, times(0)).types("96");
        verify(prices, times(0)).prices("96", "97010001");
        verify(prices, times(0)).types("97");
        verify(prices, times(0)).prices("97", "97010001");
    }

    @Test
    void typesSqlKeepsOnlyLatestPublishedMonth() throws Exception {
        String sql = new ClassPathResource("sql/regional/types.sql").getContentAsString(StandardCharsets.UTF_8);
        assertThat(sql).contains("P.SNAPSHOT_YEAR * 100 + P.SNAPSHOT_MONTH = ?");
        assertThat(sql).doesNotContain("KPAT_PRNSUMITEM");
        assertThat(sql).doesNotContain("BETWEEN ? AND ?");
    }
}
