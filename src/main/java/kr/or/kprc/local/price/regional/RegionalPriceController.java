package kr.or.kprc.local.price.regional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegionalPriceController {

    private final ObjectProvider<RegionalPriceService> prices;

    public RegionalPriceController(ObjectProvider<RegionalPriceService> prices) {
        this.prices = prices;
    }

    @GetMapping("/api/regional-prices/sheet")
    public RegionalPriceSheet sheet(
            @RequestParam(required = false) String mainId,
            @RequestParam(required = false) String typeId,
            @RequestParam(defaultValue = "false") boolean listsOnly) {
        RegionalPriceService service = prices.getIfAvailable();
        return service == null ? RegionalPriceSheet.empty() : service.sheet(mainId, typeId, listsOnly);
    }
}
