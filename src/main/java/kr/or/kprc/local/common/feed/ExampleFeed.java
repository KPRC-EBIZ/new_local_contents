package kr.or.kprc.local.common.feed;

import java.io.IOException;
import java.io.InputStream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/** classpath의 examples/minimal-feed.json. DB 연동 전 화면용 예시. */
@Component
public class ExampleFeed {

    private final JsonNode root;

    /** 파일이 없으면 기동에 실패한다. */
    public ExampleFeed(ObjectMapper mapper) throws IOException {
        try (InputStream in = ExampleFeed.class.getResourceAsStream("/examples/minimal-feed.json")) {
            if (in == null) {
                throw new IOException("examples/minimal-feed.json");
            }
            this.root = mapper.readTree(in);
        }
    }

    /** 키의 노드. 없으면 null. */
    public JsonNode get(String key) {
        return root.get(key);
    }
}
