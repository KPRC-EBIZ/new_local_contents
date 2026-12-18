package kr.or.kprc.local.price.regional;

import java.util.List;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Line;

/** 화면용 지역별 가격 시트. 대분류·품종 목록, 현재 선택, 가격 행. */
public record RegionalPriceSheet(
        List<Option> mains,
        String mainId,
        String mainName,
        List<Option> types,
        String typeId,
        String typeName,
        List<Line> rows) {

    /** 드롭다운 한 항목 */
    public record Option(String id, String name) {
    }

    /** 가격 DB가 꺼졌거나 선택할 항목이 없을 때 */
    public static RegionalPriceSheet empty() {
        return new RegionalPriceSheet(List.of(), "", "", List.of(), "", "", List.of());
    }
}
