package kr.or.kprc.local.integration.g2b;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class G2bBidFilterTests {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void keepsOnlyG2bNotices() throws Exception {
        String json = """
                {"items":[
                  {"source":"g2b","urlType":"공고 상세","title":"나라장터"},
                  {"source":"cngosi","urlType":"게시판","title":"충남게시판"},
                  {"source":"g2b","urlType":"게시판","title":"게시판링크"}
                ]}
                """;
        JsonNode kept = G2bBidFilter.keepG2b(mapper.readTree(json), mapper);
        assertThat(kept.path("items")).hasSize(1);
        assertThat(kept.path("items").get(0).path("title").asString()).isEqualTo("나라장터");
    }
}
