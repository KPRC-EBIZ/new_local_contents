package kr.or.kprc.local.price.provider;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import kr.or.kprc.local.common.feed.ExampleFeed;
import org.springframework.stereotype.Component;

/** 예시 피드의 sample 배열을 가격 워크북으로 쓰는 임시 구현. */
@Component
public class EmptyPriceDataProvider implements PriceDataProvider {

    /** examples/minimal-feed.json 의 sample. 배열이 아니면 빈 배열. */
    private final JsonNode sample;

    /** sample이 배열이 아니면 빈 배열로 둔다. */
    public EmptyPriceDataProvider(ExampleFeed feed, ObjectMapper objectMapper) {
        JsonNode node = feed.get("sample");
        this.sample = node != null && node.isArray() ? node : objectMapper.createArrayNode();
    }

    /** 예시 가격 배열 */
    @Override
    public JsonNode workbook() {
        return sample;
    }
}
