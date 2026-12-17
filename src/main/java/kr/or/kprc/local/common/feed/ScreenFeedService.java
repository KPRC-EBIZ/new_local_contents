package kr.or.kprc.local.common.feed;

import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import kr.or.kprc.local.board.LocalBoardStore;
import kr.or.kprc.local.board.dto.LocalCard;
import kr.or.kprc.local.cardnews.service.CardNewsService;
import kr.or.kprc.local.notice.service.NoticeService;
import kr.or.kprc.local.price.service.PriceService;
import kr.or.kprc.local.webdb.WebBoardService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ScreenFeedService {

    private static final String[] LISTS = {
            "cards", "posterCards", "items", "living", "mats2", "bids", "market", "ads", "sampleMonths", "catalog"
    };
    private static final String[] OBJECTS = {"posters", "research", "materialNews", "materialPhotos"};

    private final ObjectMapper mapper;
    private final NoticeService notices;
    private final CardNewsService cardNews;
    private final PriceService prices;
    private final ExampleFeed examples;
    private final LocalBoardStore received;
    private final WebBoardService webBoard;
    private final String status;

    public ScreenFeedService(ObjectMapper mapper, NoticeService notices, CardNewsService cardNews, PriceService prices,
                             ExampleFeed examples, LocalBoardStore received, WebBoardService webBoard,
                             @Value("${kprc.data.status:NOT_CONNECTED}") String status) {
        this.mapper = mapper;
        this.notices = notices;
        this.cardNews = cardNews;
        this.prices = prices;
        this.examples = examples;
        this.received = received;
        this.webBoard = webBoard;
        this.status = status == null || status.isBlank() ? "NOT_CONNECTED" : status;
    }

    public String json() {
        ObjectNode root = mapper.createObjectNode();
        root.put("dbStatus", status);
        root.put("dbMessage", message(status));
        root.set("notices", mapper.valueToTree(notices.findAll()));
        root.put("localNoticesReceived", noticesFromLiveSource());
        root.set("cards", mapper.valueToTree(cardNews.findAll()));
        Optional<List<LocalCard>> dbCards = webBoard.findCards();
        if (dbCards.isPresent()) {
            root.put("localCardsReceived", true);
            root.set("localCards", mapper.valueToTree(dbCards.get()));
            root.set("posterCards", mapper.createArrayNode());
            root.set("posters", mapper.createObjectNode());
        } else if (received.cardsReceived()) {
            root.put("localCardsReceived", true);
            root.set("localCards", mapper.valueToTree(received.cards()));
            root.set("posterCards", mapper.createArrayNode());
            root.set("posters", mapper.createObjectNode());
        } else {
            root.put("localCardsReceived", false);
            root.set("localCards", mapper.createArrayNode());
        }
        JsonNode sample = prices.workbook();
        root.set("sample", sample != null && sample.isArray() ? sample : mapper.createArrayNode());
        for (String key : LISTS) {
            if (!root.has(key)) {
                JsonNode example = examples.get(key);
                root.set(key, example != null && example.isArray() ? example : mapper.createArrayNode());
            }
        }
        for (String key : OBJECTS) {
            if (!root.has(key)) {
                JsonNode example = examples.get(key);
                root.set(key, example != null && example.isObject() ? example : mapper.createObjectNode());
            }
        }
        return mapper.writeValueAsString(root).replace("<", "\\u003c");
    }

    private boolean noticesFromLiveSource() {
        return webBoard.findNotices().isPresent() || received.noticesReceived();
    }

    private static String message(String status) {
        return switch (status) {
            case "OK" -> "등록된 자료가 없습니다.";
            case "EMPTY" -> "등록된 자료가 없습니다.";
            case "FAILED" -> "자료를 불러오지 못했습니다.";
            default -> "DB 연동 전";
        };
    }
}
