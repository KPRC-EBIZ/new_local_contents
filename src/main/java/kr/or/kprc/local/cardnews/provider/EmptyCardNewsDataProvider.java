package kr.or.kprc.local.cardnews.provider;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import kr.or.kprc.local.cardnews.dto.CardNewsItem;
import kr.or.kprc.local.common.feed.ExampleFeed;
import org.springframework.stereotype.Component;

/** 예시 피드의 cards를 카드뉴스 목록으로 읽어 둔다. */
@Component
public class EmptyCardNewsDataProvider implements CardNewsDataProvider {

    /** 기동 시 읽어 둔 카드 목록. */
    private final List<CardNewsItem> items;

    /** 예시 피드에서 카드를 읽는다. ext는 불리언일 때만 채운다. */
    public EmptyCardNewsDataProvider(ExampleFeed feed) {
        List<CardNewsItem> loaded = new ArrayList<>();
        JsonNode cards = feed.get("cards");
        if (cards != null && cards.isArray()) {
            for (JsonNode card : cards) {
                loaded.add(new CardNewsItem(
                        text(card, "cat"),
                        text(card, "br"),
                        text(card, "title"),
                        text(card, "sum"),
                        text(card, "src"),
                        text(card, "img"),
                        text(card, "href"),
                        text(card, "flag"),
                        card.has("ext") && card.get("ext").isBoolean() ? card.get("ext").asBoolean() : null,
                        text(card, "art")));
            }
        }
        this.items = List.copyOf(loaded);
    }

    /** 읽어 둔 카드 목록. */
    @Override
    public List<CardNewsItem> findAll() {
        return items;
    }

    /** JSON 문자열 필드. 없거나 null이면 null. */
    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }
}
