package kr.or.kprc.local.integration.news;

import java.net.URI;
import kr.or.kprc.local.integration.daejeon.PublicDataHttp;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class NaverNewsClient {

    private final NaverNewsProperties properties;
    private final ObjectMapper mapper;
    private final RestClient client;

    public NaverNewsClient(NaverNewsProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
        this.client = PublicDataHttp.client(properties.getTimeout());
    }

    public JsonNode search(String query) {
        String base = properties.getBaseUrl().replaceAll("/$", "");
        String path = properties.getNewsPath().startsWith("/")
                ? properties.getNewsPath()
                : "/" + properties.getNewsPath();
        URI uri = UriComponentsBuilder.fromUriString(base + path)
                .queryParam("query", query)
                .queryParam("display", properties.getDisplay())
                .queryParam("start", 1)
                .queryParam("sort", properties.getSort())
                .queryParam("format", "json")
                .build()
                .encode()
                .toUri();
        String body = client.get()
                .uri(uri)
                .header("X-NCP-APIGW-API-KEY-ID", properties.getClientId().trim())
                .header("X-NCP-APIGW-API-KEY", properties.getClientSecret().trim())
                .retrieve()
                .body(String.class);
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("네이버 뉴스 응답이 비어 있습니다.");
        }
        return mapper.readTree(body);
    }
}
