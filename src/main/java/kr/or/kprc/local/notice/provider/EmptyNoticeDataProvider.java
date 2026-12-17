package kr.or.kprc.local.notice.provider;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import kr.or.kprc.local.board.LocalBoardStore;
import kr.or.kprc.local.common.feed.ExampleFeed;
import kr.or.kprc.local.notice.dto.NoticeItem;
import kr.or.kprc.local.webdb.WebBoardService;
import org.springframework.stereotype.Component;

@Component
public class EmptyNoticeDataProvider implements NoticeDataProvider {

    private final WebBoardService webBoard;
    private final LocalBoardStore received;
    private final List<NoticeItem> items;

    public EmptyNoticeDataProvider(WebBoardService webBoard, ExampleFeed feed, LocalBoardStore received) {
        this.webBoard = webBoard;
        this.received = received;
        List<NoticeItem> loaded = new ArrayList<>();
        JsonNode notices = feed.get("notices");
        if (notices != null && notices.isArray()) {
            for (JsonNode notice : notices) {
                String image = text(notice, "image");
                if (image == null || image.isBlank()) {
                    image = text(notice, "img");
                }
                loaded.add(new NoticeItem(text(notice, "br"), text(notice, "title"), text(notice, "date"), image));
            }
        }
        this.items = List.copyOf(loaded);
    }

    @Override
    public List<NoticeItem> findAll() {
        Optional<List<NoticeItem>> fromDb = webBoard.findNotices();
        if (fromDb.isPresent()) {
            return fromDb.get();
        }
        if (received.noticesReceived()) {
            return received.notices();
        }
        return items;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }
}
