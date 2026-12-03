package kr.or.kprc.local.support;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import kr.or.kprc.local.notice.dto.NoticeItem;
import org.springframework.core.io.ClassPathResource;

public final class ArchivedFixtureReader {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<NoticeItem> notices() {
        return read("fixtures/notices.json", new TypeReference<List<NoticeItem>>() {
        });
    }

    public JsonNode prices() {
        return read("fixtures/sample-prices.json", new TypeReference<JsonNode>() {
        });
    }

    private <T> T read(String path, TypeReference<T> type) {
        try {
            return mapper.readValue(new ClassPathResource(path).getInputStream(), type);
        } catch (IOException ex) {
            throw new UncheckedIOException(path, ex);
        }
    }
}
