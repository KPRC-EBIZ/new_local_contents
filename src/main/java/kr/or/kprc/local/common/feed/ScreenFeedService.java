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

/** shell 화면에 넣는 통합 JSON. 비어 있는 키는 예시 피드로 채운다. */
@Service
public class ScreenFeedService {

    /** 실시간 값이 없을 때 예시에서 채우는 배열 키 */
    private static final String[] LISTS = {
            "cards", "posterCards", "items", "living", "mats2", "bids", "market", "ads", "sampleMonths", "catalog"
    };
    /** 실시간 값이 없을 때 예시에서 채우는 객체 키 */
    private static final String[] OBJECTS = {"posters", "research", "materialNews", "materialPhotos"};

    private final ObjectMapper mapper;
    private final NoticeService notices;
    private final CardNewsService cardNews;
    private final PriceService prices;
    private final ExampleFeed examples;
    private final LocalBoardStore received;
    private final WebBoardService webBoard;
    /** kprc.data.status. 비어 있으면 NOT_CONNECTED */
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

    /** 공지·카드·가격·예시를 한 JSON으로 만든다. < 는 유니코드로 이스케이프. */
    public String json() {
        ObjectNode root = mapper.createObjectNode();
        root.put("dbStatus", status);
        root.put("dbMessage", message(status));
        root.set("notices", mapper.valueToTree(notices.findAll()));
        root.put("localNoticesReceived", noticesFromLiveSource());
        root.set("cards", mapper.valueToTree(cardNews.findAll()));
        Optional<List<LocalCard>> dbCards = webBoard.findCards();
        // 웹 DB 카드가 있으면 수신 저장소보다 먼저 쓴다.
        if (dbCards.isPresent()) {
            root.put("localCardsReceived", true);
            root.set("localCards", mapper.valueToTree(dbCards.get()));
            root.set("posterCards", mapper.createArrayNode());
            root.set("posters", mapper.createObjectNode());
        } else if (received.cardsReceived()) {
            // 푸시로 받은 카드
            root.put("localCardsReceived", true);
            root.set("localCards", mapper.valueToTree(received.cards()));
            root.set("posterCards", mapper.createArrayNode());
            root.set("posters", mapper.createObjectNode());
        } else {
            // 카드가 없으면 빈 배열
            root.put("localCardsReceived", false);
            root.set("localCards", mapper.createArrayNode());
        }
        boolean marketReady = received.marketReceived();
        root.put("localMarketReceived", marketReady);
        root.set("localMarkets", mapper.valueToTree(marketReady ? received.markets() : List.of()));
        root.put("localAnalysisReceived", received.analysisReceived());
        root.set("localAnalyses", mapper.valueToTree(received.analysisReceived() ? received.analyses() : List.of()));
        root.put("localNewsReceived", received.newsReceived());
        root.set("localNews", mapper.valueToTree(received.newsReceived() ? received.news() : List.of()));
        // 가격 워크북. 배열이 아니면 빈 배열.
        JsonNode sample = prices.workbook();
        root.set("sample", sample != null && sample.isArray() ? sample : mapper.createArrayNode());
        // 아직 없는 배열·객체 키는 예시 JSON으로 채운다.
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

    /** 웹 DB 또는 수신 저장소에 공지가 있으면 true */
    private boolean noticesFromLiveSource() {
        return webBoard.findNotices().isPresent() || received.noticesReceived();
    }

    /** dbStatus에 대응하는 안내 문구 */
    private static String message(String status) {
        return switch (status) {
            case "OK" -> "등록된 자료가 없습니다.";
            case "EMPTY" -> "등록된 자료가 없습니다.";
            case "FAILED" -> "자료를 불러오지 못했습니다.";
            default -> "DB 연동 전";
        };
    }
}
