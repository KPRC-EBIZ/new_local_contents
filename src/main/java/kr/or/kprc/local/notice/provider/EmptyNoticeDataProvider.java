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

/** 공지 목록. WEB DB, 수신 저장소, 예시 피드 순으로 고른다. */
@Component
public class EmptyNoticeDataProvider implements NoticeDataProvider {

    private final WebBoardService webBoard;
    private final LocalBoardStore received;
    /** 예시 피드에서 읽어 둔 기본 공지. */
    private final List<NoticeItem> items;

    /** 예시 피드의 notices를 기본 목록으로 읽는다. image가 없으면 img를 쓴다. */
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

    /** DB가 있으면 DB, 수신분이 있으면 수신분, 아니면 예시 공지. */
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

    /** JSON 문자열 필드. 없거나 null이면 null. */
    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }
}
