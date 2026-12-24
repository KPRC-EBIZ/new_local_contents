package kr.or.kprc.local.price.regional;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Flat;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Line;
import org.junit.jupiter.api.Test;

class RegionalPriceLinesTest {

    @Test
    void tableKeepsLatestMonthAndTrendKeepsEachMonth() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                row("SN2", 2026, 12, 1, "P1", "D10", "801", "부산", 930L),
                row("SN2", 2026, 12, 1, "P1", "D10", "401", "대전", 850L),
                row("SN2", 2026, 12, 1, "P2", "D13", "801", "부산", 925L),
                row("SN1", 2026, 11, 1, "P1", "D10", "801", "부산", 900L),
                row("SN1", 2026, 11, 1, "P1", "D10", "401", "대전", 800L)));

        assertThat(lines).extracting(Line::spec).containsExactly("D10", "D13");
        assertThat(lines.get(0).month()).isEqualTo(12);
        assertThat(lines.get(0).prices()).containsEntry("부산", 930L).containsEntry("대전", 850L);
        assertThat(lines.get(0).latest()).containsEntry("부산", 930L);
        assertThat(lines.get(0).trend()).hasSize(2);
        assertThat(lines.get(0).trend().get(0).year()).isEqualTo(2026);
        assertThat(lines.get(0).trend().get(0).month()).isEqualTo(11);
        assertThat(lines.get(0).trend().get(0).prices()).containsEntry("부산", 900L);
        assertThat(lines.get(0).trend().get(1).prices()).containsEntry("부산", 930L);
        assertThat(lines.get(1).trend()).hasSize(1);
        assertThat(lines.get(1).trend().get(0).month()).isEqualTo(12);
    }

    @Test
    void legacyMonthsJoinSameRowOnGraph() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2024, 1, 1, "품명", "업체", "D10", "801", "부산", 700L),
                named(2026, 10, 1, "품명", "업체", "D10", "801", "부산", 880L),
                named(2026, 11, 1, "품명", "업체", "D10", "801", "부산", 900L),
                named(2026, 12, 1, "품명", "업체", "D10", "801", "부산", 930L)));

        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).trend()).hasSize(36);
        assertThat(lines.get(0).trend().get(0).prices()).containsEntry("부산", 700L);
        assertThat(lines.get(0).trend().get(33).prices()).containsEntry("부산", 880L);
        assertThat(lines.get(0).trend().get(35).prices()).containsEntry("부산", 930L);
    }

    @Test
    void highestVersionOfLatestMonthWins() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2026, 11, 1, "품명", "업체", "D10", "801", "부산", 100L),
                named(2026, 12, 1, "품명", "업체", "D10", "801", "부산", 200L),
                named(2026, 12, 2, "품명", "업체", "D10", "801", "부산", 300L),
                named(2027, 1, 1, "품명", "업체", "D10", "801", "부산", 400L),
                named(2027, 1, 2, "품명", "업체", "D10", "801", "부산", 500L),
                named(2027, 1, 2, "품명", "업체", "D10", "401", "대전", 510L)));

        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).year()).isEqualTo(2027);
        assertThat(lines.get(0).month()).isEqualTo(1);
        assertThat(lines.get(0).version()).isEqualTo(2);
        assertThat(lines.get(0).prices()).containsEntry("부산", 500L).containsEntry("대전", 510L);
        assertThat(lines.get(0).trend()).hasSize(3);
        assertThat(lines.get(0).trend().get(0).month()).isEqualTo(11);
        assertThat(lines.get(0).trend().get(1).prices()).containsEntry("부산", 300L);
        assertThat(lines.get(0).trend().get(2).prices()).containsEntry("부산", 500L);
    }

    @Test
    void trendKeepsOnlyLatestThirtySixMonths() {
        List<Flat> flats = new java.util.ArrayList<>();
        for (int year = 2023; year <= 2026; year++) {
            for (int month = 1; month <= 12; month++) {
                flats.add(named(year, month, 1, "품명", "업체", "D10", "801", "부산", (long) (year * 100 + month)));
            }
        }
        List<Line> lines = RegionalPriceLines.pivot(flats);

        assertThat(lines.get(0).year()).isEqualTo(2026);
        assertThat(lines.get(0).month()).isEqualTo(12);
        assertThat(lines.get(0).trend()).hasSize(36);
        assertThat(lines.get(0).trend().get(0).year()).isEqualTo(2024);
        assertThat(lines.get(0).trend().get(0).month()).isEqualTo(1);
        assertThat(lines.get(0).trend().get(35).year()).isEqualTo(2026);
        assertThat(lines.get(0).trend().get(35).month()).isEqualTo(12);
        assertThat(lines.get(0).prices()).containsEntry("부산", 202612L);
    }

    @Test
    void specsSortByNumberSizeThenText() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2026, 12, 1, "품명", "업체", "100(㎜)×100(㎜), 8(㎜), 12.06(㎏/m), 6~12(㎜)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "100(㎜)×100(㎜)×6.0(㎜)×9.0(㎜), 18.0(㎏/m)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "100 (㎜)×75(㎜)×3.2(㎜)×4.5(㎜), 7.58(㎏/m)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "25(㎜)×50(㎜), 3(㎜), 1.12(㎏/m), 6~12(㎜)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "25(㎜)×25(㎜), 3(㎜), 1.12(㎏/m), 6~12(㎜)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "12.06(㎜)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "2.5(㎜)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "1.12(㎜)", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "형강", "801", "부산", 1L),
                named(2026, 12, 1, "품명", "업체", "", "801", "부산", 1L)));

        assertThat(lines).extracting(Line::spec).containsExactly(
                "",
                "형강",
                "1.12(㎜)",
                "2.5(㎜)",
                "12.06(㎜)",
                "25(㎜)×25(㎜), 3(㎜), 1.12(㎏/m), 6~12(㎜)",
                "25(㎜)×50(㎜), 3(㎜), 1.12(㎏/m), 6~12(㎜)",
                "100 (㎜)×75(㎜)×3.2(㎜)×4.5(㎜), 7.58(㎏/m)",
                "100(㎜)×100(㎜)×6.0(㎜)×9.0(㎜), 18.0(㎏/m)",
                "100(㎜)×100(㎜), 8(㎜), 12.06(㎏/m), 6~12(㎜)");
    }

    @Test
    void sortsByItemVendorThenSpec() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2026, 12, 1, "나", "가", "D2", "801", "부산", 1L),
                named(2026, 12, 1, "가", "나", "D1", "801", "부산", 1L),
                named(2026, 12, 1, "가", "가", "D9", "801", "부산", 1L),
                named(2026, 12, 1, "가", "가", "D1", "801", "부산", 1L)));

        assertThat(lines).extracting(line -> line.itemName() + line.vendorName() + line.spec())
                .containsExactly("가가D1", "가가D9", "가나D1", "나가D2");
    }

    @Test
    void sameLabelAcrossRegionsIsOneRow() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                row("SN2", 2026, 12, 1, "P1", "1", "D10", "100", "전국", 900L),
                row("SN2", 2026, 12, 1, "P1", "16", "D10", "801", "부산", 930L),
                row("SN2", 2026, 12, 1, "P1", "14", "D10", "601", "광주", 920L)));
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).prices()).containsEntry("부산", 930L).containsEntry("광주", 920L).doesNotContainKey("전국");
    }

    @Test
    void latestMonthPriceKeepsRegionNamesWithoutSaleMarks() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                new Flat("SN", 2026, 12, 1, "P", "S", "품명", "업체", "D10", "D10", "㎏", "2", "100", "전국", 900L, "1"),
                new Flat("SN", 2026, 12, 1, "P", "S", "품명", "업체", "D10", "D10", "㎏", "2", "801", "부산", 930L, "3")));
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).prices()).containsOnlyKeys("부산");
    }

    @Test
    void rowWithoutListedRegionPriceIsExcluded() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2026, 12, 1, "전국만", "업체", "D10", "100", "전국", 900L),
                named(2026, 12, 1, "부산있음", "업체", "D10", "801", "부산", 930L),
                named(2026, 12, 1, "서울만", "업체", "D10", "101", "서울", 910L)));
        assertThat(lines).extracting(Line::itemName).containsExactly("부산있음");
    }

    @Test
    void nationwidePriceKeepsNationwideEvenWhenSpecMentionsJeju() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2026, 12, 1, "PF보드", "업체", "30T, 제주지역", "100", "전국", 12000L),
                named(2026, 12, 1, "부산 가격", "업체", "30T, 제주지역", "801", "부산", 930L)));
        assertThat(lines).extracting(Line::itemName).containsExactly("부산 가격");
        assertThat(lines.get(0).prices()).containsEntry("부산", 930L).doesNotContainKey("제주");
    }

    @Test
    void itemWithoutLatestMonthIsExcluded() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2026, 3, 1, "감귤", "시장거래가격", "노지귤 / 1kg", "801", "부산", 5240L),
                named(2026, 10, 1, "감귤", "시장거래가격", "노지귤 / 1kg", "801", "부산", null),
                named(2026, 11, 1, "한라봉", "시장거래가격", "한라봉 / 1kg", "801", "부산", 8000L),
                named(2026, 12, 1, "하우스귤", "시장거래가격", "하우스귤 / 1kg", "801", "부산", 12610L)), 202612);

        assertThat(lines).extracting(Line::itemName).containsExactly("하우스귤");
        assertThat(lines.get(0).month()).isEqualTo(12);
        assertThat(lines.get(0).prices()).containsEntry("부산", 12610L);
    }

    @Test
    void gapThenLatestMonthKeepsPastPriceOnGraph() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                named(2024, 1, 1, "품명", "업체", "D10", "801", "부산", 700L),
                named(2026, 12, 1, "품명", "업체", "D10", "801", "부산", 930L)), 202612);

        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).prices()).containsEntry("부산", 930L);
        assertThat(lines.get(0).trend().get(0).prices()).containsEntry("부산", 700L);
        assertThat(lines.get(0).trend().get(20).prices()).isEmpty();
        assertThat(lines.get(0).trend().get(35).prices()).containsEntry("부산", 930L);
    }

    @Test
    void newerLatestMonthDropsItemsMissingThatMonth() {
        List<Flat> flats = List.of(
                named(2026, 12, 1, "작년", "업체", "D10", "801", "부산", 900L),
                named(2026, 12, 1, "올해", "업체", "D13", "801", "부산", 910L),
                named(2027, 1, 1, "올해", "업체", "D13", "801", "부산", 940L),
                named(2024, 2, 1, "공백후", "업체", "D16", "801", "부산", 700L),
                named(2027, 1, 1, "공백후", "업체", "D16", "801", "부산", 950L));

        List<Line> december = RegionalPriceLines.pivot(flats, 202612);
        assertThat(december).extracting(Line::itemName).containsExactly("올해", "작년");
        assertThat(december.get(0).prices()).containsEntry("부산", 910L);

        List<Line> january = RegionalPriceLines.pivot(flats, 202701);
        assertThat(january).extracting(Line::itemName).containsExactly("공백후", "올해");
        assertThat(january.get(0).prices()).containsEntry("부산", 950L);
        assertThat(january.get(0).trend().get(0).prices()).containsEntry("부산", 700L);
        assertThat(january.get(1).year()).isEqualTo(2027);
        assertThat(january.get(1).month()).isEqualTo(1);
        assertThat(january.get(1).prices()).containsEntry("부산", 940L);
        assertThat(january.get(0).trend()).hasSize(36);
        assertThat(january.get(0).trend().get(0).year()).isEqualTo(2024);
        assertThat(january.get(0).trend().get(0).month()).isEqualTo(2);
        assertThat(january.get(1).trend()).hasSize(2);
        assertThat(january.get(1).trend().get(0).month()).isEqualTo(12);
        assertThat(january.get(1).trend().get(1).month()).isEqualTo(1);
    }

    @Test
    void trendStartsAtFirstListedPriceMonthAndKeepsInnerGaps() {
        List<Line> full = RegionalPriceLines.pivot(List.of(
                named(2024, 1, 1, "삼년", "업체", "D10", "801", "부산", 700L),
                named(2026, 12, 1, "삼년", "업체", "D10", "801", "부산", 930L)), 202612);
        assertThat(full.get(0).trend()).hasSize(36);
        assertThat(full.get(0).trend().get(0).year()).isEqualTo(2024);
        assertThat(full.get(0).trend().get(0).month()).isEqualTo(1);

        List<Line> late = RegionalPriceLines.pivot(List.of(
                named(2025, 12, 1, "일년", "업체", "D10", "801", "부산", 800L),
                named(2026, 12, 1, "일년", "업체", "D10", "801", "부산", 930L)), 202612);
        assertThat(late.get(0).trend()).hasSize(13);
        assertThat(late.get(0).trend().get(0).year()).isEqualTo(2025);
        assertThat(late.get(0).trend().get(0).month()).isEqualTo(12);
        assertThat(late.get(0).trend().get(1).prices()).isEmpty();
        assertThat(late.get(0).trend().get(12).prices()).containsEntry("부산", 930L);

        List<Line> moved = RegionalPriceLines.pivot(List.of(
                named(2026, 1, 1, "일년", "업체", "D10", "801", "부산", 800L),
                named(2027, 1, 1, "일년", "업체", "D10", "801", "부산", 940L)), 202701);
        assertThat(moved.get(0).trend().get(0).year()).isEqualTo(2026);
        assertThat(moved.get(0).trend().get(0).month()).isEqualTo(1);
        assertThat(moved.get(0).trend().get(moved.get(0).trend().size() - 1).year()).isEqualTo(2027);
        assertThat(moved.get(0).trend().get(moved.get(0).trend().size() - 1).month()).isEqualTo(1);
        assertThat(moved.get(0).trend()).hasSize(13);
    }

    @Test
    void differentSpecStaysSeparate() {
        List<Line> lines = RegionalPriceLines.pivot(List.of(
                row("SN2", 2026, 12, 1, "P1", "D10", "801", "부산", 930L),
                row("SN2", 2026, 12, 1, "P1", "D13", "401", "대전", 850L)));
        assertThat(lines).extracting(Line::spec).containsExactly("D10", "D13");
    }

    private static Flat named(int year, int month, int version, String item, String vendor, String spec, String regionId, String region, Long price) {
        return new Flat("SN", year, month, version, "P", "S", item, vendor, spec, spec, "㎏", "2", regionId, region, price, null);
    }

    private static Flat row(String snapshot, int year, int month, int version, String prod, String spec, String regionId, String region, Long price) {
        return row(snapshot, year, month, version, prod, "S", spec, regionId, region, price);
    }

    private static Flat row(String snapshot, int year, int month, int version, String prod, String sale, String spec, String regionId, String region, Long price) {
        return new Flat(snapshot, year, month, version, prod, sale, "품명", "업체", spec, spec, "㎏", "2", regionId, region, price, null);
    }
}
