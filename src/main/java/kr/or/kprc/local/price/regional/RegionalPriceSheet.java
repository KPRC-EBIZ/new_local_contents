package kr.or.kprc.local.price.regional;

import java.util.List;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Line;

public record RegionalPriceSheet(
        List<Option> mains,
        String mainId,
        String mainName,
        List<Option> types,
        String typeId,
        String typeName,
        List<Line> rows) {

    public record Option(String id, String name) {
    }

    public static RegionalPriceSheet empty() {
        return new RegionalPriceSheet(List.of(), "", "", List.of(), "", "", List.of());
    }
}
