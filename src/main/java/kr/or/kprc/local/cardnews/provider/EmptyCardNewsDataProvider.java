package kr.or.kprc.local.cardnews.provider;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import kr.or.kprc.local.cardnews.dto.CardNewsItem;
import kr.or.kprc.local.common.feed.ExampleFeed;
import org.springframework.stereotype.Component;

@Component
public class EmptyCardNewsDataProvider implements CardNewsDataProvider {

    private final List<CardNewsItem> items;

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

    @Override
    public List<CardNewsItem> findAll() {
        return items;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }
}
