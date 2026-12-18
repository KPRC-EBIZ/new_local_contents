package kr.or.kprc.local.price.service;

import tools.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import kr.or.kprc.local.price.provider.PriceDataProvider;
import org.springframework.stereotype.Service;

/** 화면과 피드가 쓰는 가격 워크북 조회. */
@Service
public class PriceService {

    private final PriceDataProvider prices;

    public PriceService(PriceDataProvider prices) {
        this.prices = prices;
    }

    /** 공급자가 준 워크북 그대로 */
    public JsonNode workbook() {
        return prices.workbook();
    }

    /** 워크북 각 항목의 id 목록 */
    public List<String> workbookItems() {
        List<String> ids = new ArrayList<>();
        for (JsonNode item : prices.workbook()) {
            ids.add(item.path("id").asString());
        }
        return List.copyOf(ids);
    }
}
