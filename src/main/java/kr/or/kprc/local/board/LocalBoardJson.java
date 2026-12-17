package kr.or.kprc.local.board;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import kr.or.kprc.local.board.dto.LocalCard;
import kr.or.kprc.local.notice.dto.NoticeItem;

public final class LocalBoardJson {

    private LocalBoardJson() {
    }

    public static List<NoticeItem> notices(JsonNode body) {
        List<NoticeItem> items = new ArrayList<>();
        for (JsonNode node : array(body)) {
            String image = text(node, "image");
            if (image.isEmpty()) {
                image = text(node, "img");
            }
            items.add(new NoticeItem(text(node, "br"), text(node, "title"), text(node, "date"), image));
        }
        return List.copyOf(items);
    }

    public static List<LocalCard> cards(JsonNode body) {
        List<LocalCard> items = new ArrayList<>();
        for (JsonNode node : array(body)) {
            items.add(new LocalCard(text(node, "br"), text(node, "title"), text(node, "date"), text(node, "img")));
        }
        return List.copyOf(items);
    }

    private static List<JsonNode> array(JsonNode body) {
        if (body == null || !body.isArray()) {
            throw new LocalBoardFormatException("본문은 JSON 배열이어야 합니다.");
        }
        List<JsonNode> nodes = new ArrayList<>();
        for (JsonNode node : body) {
            if (node == null || !node.isObject()) {
                throw new LocalBoardFormatException("배열 원소는 JSON 객체여야 합니다.");
            }
            nodes.add(node);
        }
        return nodes;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isMissingNode()) {
            return "";
        }
        if (!value.isTextual()) {
            throw new LocalBoardFormatException(field + " 값은 JSON 문자열이어야 합니다.");
        }
        return value.asString();
    }
}
