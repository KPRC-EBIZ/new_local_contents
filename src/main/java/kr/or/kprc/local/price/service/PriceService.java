package kr.or.kprc.local.price.service;

import tools.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import kr.or.kprc.local.price.provider.PriceDataProvider;
import org.springframework.stereotype.Service;

@Service
public class PriceService {

    private final PriceDataProvider prices;

    public PriceService(PriceDataProvider prices) {
        this.prices = prices;
    }

    public JsonNode workbook() {
        return prices.workbook();
    }

    public List<String> workbookItems() {
        List<String> ids = new ArrayList<>();
        for (JsonNode item : prices.workbook()) {
            ids.add(item.path("id").asString());
        }
        return List.copyOf(ids);
    }
}
