package kr.or.kprc.local.price.regional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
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
        when(prices.prices("M1", "T1")).thenReturn(List.of(
                new Flat("s", 2026, 11, 1, "p", "c", "이형철근", "업체", "D10", "D10", "ton", "1", "r", "부산", 1000L, null)));

        RegionalPriceService service = new RegionalPriceService(prices);
        service.sheet("M1", "T1", false);
        service.clearCache();
        service.sheet("M1", "T1", false);

        verify(prices, times(2)).prices("M1", "T1");
        verify(prices, times(2)).categories();
    }
}
