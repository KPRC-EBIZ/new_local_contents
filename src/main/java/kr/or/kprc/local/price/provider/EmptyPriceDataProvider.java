package kr.or.kprc.local.price.provider;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import kr.or.kprc.local.common.feed.ExampleFeed;
import org.springframework.stereotype.Component;

@Component
public class EmptyPriceDataProvider implements PriceDataProvider {

    private final JsonNode sample;

    public EmptyPriceDataProvider(ExampleFeed feed, ObjectMapper objectMapper) {
        JsonNode node = feed.get("sample");
        this.sample = node != null && node.isArray() ? node : objectMapper.createArrayNode();
    }

    @Override
    public JsonNode workbook() {
        return sample;
    }
}
