package kr.or.kprc.local.price.regional;

import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
public class RegionalPriceService {

    private final RegionalPriceRepository prices;

    public RegionalPriceService(RegionalPriceRepository prices) {
        this.prices = prices;
    }

    public RegionalPriceSheet sheet(String mainId, String typeId, boolean listsOnly) {
        List<RegionalPriceSheet.Option> mains = prices.categories();
        RegionalPriceSheet.Option main = pick(mains, mainId, "공통자재");
        if (main == null) {
            return RegionalPriceSheet.empty();
        }
        List<RegionalPriceSheet.Option> types = prices.types(main.id());
        RegionalPriceSheet.Option type = pick(types, typeId, null);
        List<RegionalPriceLines.Line> rows = listsOnly || type == null
                ? List.of()
                : RegionalPriceLines.pivot(prices.prices(main.id(), type.id()));
        return new RegionalPriceSheet(
                mains,
                main.id(),
                main.name(),
                types,
                type == null ? "" : type.id(),
                type == null ? "" : type.name(),
                rows);
    }

    private static RegionalPriceSheet.Option pick(List<RegionalPriceSheet.Option> options, String id, String name) {
        if (id != null && !id.isBlank()) {
            for (RegionalPriceSheet.Option option : options) {
                if (id.equals(option.id())) {
                    return option;
                }
            }
        }
        if (name != null) {
            for (RegionalPriceSheet.Option option : options) {
                if (name.equals(option.name())) {
                    return option;
                }
            }
        }
        return options.isEmpty() ? null : options.get(0);
    }
}
