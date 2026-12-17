package kr.or.kprc.local.integration.daejeon;

import java.net.URI;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public final class PublicDataHttp {

    private PublicDataHttp() {
    }

    public static RestClient client(Duration timeout) {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
        factory.setReadTimeout(timeout);
        return RestClient.builder().requestFactory(factory).build();
    }

    public static JsonNode getJson(RestClient client, ObjectMapper mapper, String baseUrl, String operation,
            String serviceKey, Map<String, ?> params) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl.replaceAll("/$", "") + "/" + operation)
                .queryParam("serviceKey", serviceKey);
        params.forEach((k, v) -> {
            if (v != null) {
                builder.queryParam(k, v);
            }
        });
        URI uri = builder.encode().build().toUri();
        String body = client.get().uri(uri).retrieve().body(String.class);
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("빈 응답: " + operation);
        }
        return mapper.readTree(body);
    }

    public static JsonNode items(JsonNode root) {
        JsonNode response = unwrapResponse(root);
        JsonNode header = response.path("header");
        String code = text(header, "resultCode");
        if (!code.isEmpty() && !"00".equals(code) && !"0".equals(code) && !"0000".equals(code)) {
            throw new IllegalStateException("API 오류 " + code + ": " + text(header, "resultMsg"));
        }
        JsonNode items = response.path("body").path("items");
        if (items.isMissingNode() || items.isNull()) {
            return mapperEmptyArray();
        }
        if (items.isArray()) {
            return items;
        }
        JsonNode item = items.path("item");
        if (item.isMissingNode() || item.isNull()) {
            return items.isObject() ? items : mapperEmptyArray();
        }
        return item;
    }

    public static int totalCount(JsonNode root) {
        JsonNode n = unwrapResponse(root).path("body").path("totalCount");
        return n.isNumber() ? n.asInt() : 0;
    }

    public static String text(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? "" : v.asString().trim();
    }

    /** 정상 response 또는 nkoneps ResponseError 래퍼를 풀어 header/body에 접근. */
    private static JsonNode unwrapResponse(JsonNode root) {
        JsonNode response = root.path("response");
        if (!response.isMissingNode()) {
            return response;
        }
        var fields = root.properties().iterator();
        while (fields.hasNext()) {
            var field = fields.next();
            if (field.getKey() != null && field.getKey().contains("ResponseError")) {
                return field.getValue();
            }
        }
        return root;
    }

    private static JsonNode mapperEmptyArray() {
        return tools.jackson.databind.node.JsonNodeFactory.instance.arrayNode();
    }
}
