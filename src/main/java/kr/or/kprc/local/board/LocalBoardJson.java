package kr.or.kprc.local.board;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import kr.or.kprc.local.board.dto.LocalCard;
import kr.or.kprc.local.board.dto.LocalMarket;
import kr.or.kprc.local.notice.dto.NoticeItem;

/** 수신 JSON 배열을 공지·카드로 바꾼다. 형식이 아니면 예외를 던진다. */
public final class LocalBoardJson {

    /** 인스턴스를 만들지 않는다. */
    private LocalBoardJson() {
    }

    /** 공지 배열을 읽는다. image가 없으면 img를 쓴다. */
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

    /** 카드 배열을 읽는다. */
    public static List<LocalCard> cards(JsonNode body) {
        List<LocalCard> items = new ArrayList<>();
        for (JsonNode node : array(body)) {
            items.add(new LocalCard(text(node, "br"), text(node, "title"), text(node, "date"), text(node, "img")));
        }
        return List.copyOf(items);
    }

    /** 시황 배열을 읽는다. 예전 단일 객체도 받는다. */
    public static List<LocalMarket> markets(JsonNode body) {
        return contents(body);
    }

    /** 지회·품목 콘텐츠 배열을 읽는다. */
    public static List<LocalMarket> contents(JsonNode body) {
        if (body != null && body.isObject()) {
            return List.of(content(body));
        }
        List<LocalMarket> items = new ArrayList<>();
        for (JsonNode node : array(body)) {
            items.add(content(node));
        }
        return List.copyOf(items);
    }

    private static LocalMarket content(JsonNode node) {
        return new LocalMarket(text(node, "branch"), text(node, "itemId"), text(node, "title"), text(node, "html"));
    }

    /** 본문이 객체 배열인지 확인하고 원소를 모은다. */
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

    /** 문자열 필드를 읽는다. 없으면 빈 문자열, 문자열이 아니면 예외. */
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
