package kr.or.kprc.local.price.regional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 지역별 가격 시트 API. 가격 DB가 꺼져 있으면 빈 시트를 준다. */
@RestController
public class RegionalPriceController {

    /** 가격 DB가 꺼지면 서비스 빈이 없다. */
    private final ObjectProvider<RegionalPriceService> prices;

    public RegionalPriceController(ObjectProvider<RegionalPriceService> prices) {
        this.prices = prices;
    }

    /** 대분류·품종 시트. listsOnly면 드롭다운만 채운다. */
    @GetMapping("/api/regional-prices/sheet")
    public RegionalPriceSheet sheet(
            @RequestParam(required = false) String mainId,
            @RequestParam(required = false) String typeId,
            @RequestParam(defaultValue = "false") boolean listsOnly) {
        RegionalPriceService service = prices.getIfAvailable();
        return service == null ? RegionalPriceSheet.empty() : service.sheet(mainId, typeId, listsOnly);
    }
}
