package kr.or.kprc.local.integration.g2b;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** 입찰 JSON에서 나라장터(source=g2b) 공고만 남긴다. */
public final class G2bBidFilter {

    private G2bBidFilter() {
    }

    /** 파싱된 입찰 블록의 items를 나라장터 공고만으로 바꾼다. */
    public static JsonNode keepG2b(JsonNode root, ObjectMapper mapper) {
        if (!(root instanceof ObjectNode obj) || !obj.path("items").isArray()) {
            return root;
        }
        ArrayNode kept = mapper.createArrayNode();
        for (JsonNode item : obj.path("items")) {
            if (isG2b(item)) {
                kept.add(item);
            }
        }
        obj.set("items", kept);
        return obj;
    }

    /** 입찰 JSON 문자열에서 나라장터 공고만 남긴다. 깨진 JSON은 빈 목록. */
    public static String keepG2bJson(String json, ObjectMapper mapper) {
        try {
            return mapper.writeValueAsString(keepG2b(mapper.readTree(json), mapper));
        } catch (Exception ex) {
            return "{\"items\":[]}";
        }
    }

    /** 나라장터 API 공고인지. 게시판 링크 항목은 제외한다. */
    public static boolean isG2b(JsonNode item) {
        return "g2b".equals(text(item, "source")) && !"게시판".equals(text(item, "urlType"));
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? "" : v.asString();
    }
}
