package kr.or.kprc.local.notice.provider;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import kr.or.kprc.local.common.feed.ExampleFeed;
import kr.or.kprc.local.notice.dto.NoticeItem;
import org.springframework.stereotype.Component;

@Component
public class EmptyNoticeDataProvider implements NoticeDataProvider {

    private final List<NoticeItem> items;

    public EmptyNoticeDataProvider(ExampleFeed feed) {
        List<NoticeItem> loaded = new ArrayList<>();
        JsonNode notices = feed.get("notices");
        if (notices != null && notices.isArray()) {
            for (JsonNode notice : notices) {
                loaded.add(new NoticeItem(text(notice, "br"), text(notice, "title"), text(notice, "date")));
            }
        }
        this.items = List.copyOf(loaded);
    }

    @Override
    public List<NoticeItem> findAll() {
        return items;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }
}
