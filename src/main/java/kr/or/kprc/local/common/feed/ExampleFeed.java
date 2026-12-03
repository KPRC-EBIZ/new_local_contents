package kr.or.kprc.local.common.feed;

import java.io.IOException;
import java.io.InputStream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class ExampleFeed {

    private final JsonNode root;

    public ExampleFeed(ObjectMapper mapper) throws IOException {
        try (InputStream in = ExampleFeed.class.getResourceAsStream("/examples/minimal-feed.json")) {
            if (in == null) {
                throw new IOException("examples/minimal-feed.json");
            }
            this.root = mapper.readTree(in);
        }
    }

    public JsonNode get(String key) {
        return root.get(key);
    }
}
