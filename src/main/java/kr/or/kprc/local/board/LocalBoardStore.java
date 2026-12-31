package kr.or.kprc.local.board;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import kr.or.kprc.local.board.dto.LocalCard;
import kr.or.kprc.local.board.dto.LocalMarket;
import kr.or.kprc.local.notice.dto.NoticeItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 수신한 공지·카드를 메모리에 두고 JSON 파일로 남긴다. */
@Component
public class LocalBoardStore {

    private final ObjectMapper mapper;
    /** 저장 파일. 기본 경로는 data/local-board.json. */
    private final Path file;
    private List<NoticeItem> notices;
    private List<LocalCard> cards;
    private List<LocalMarket> markets = List.of();
    private List<LocalMarket> analyses = List.of();
    private List<LocalMarket> news = List.of();
    /** 공지를 한 번이라도 받았는지. 아니면 빈 목록을 돌려준다. */
    private boolean noticesReceived;
    /** 카드를 한 번이라도 받았는지. 아니면 빈 목록을 돌려준다. */
    private boolean cardsReceived;
    /** 시황을 한 번이라도 받았는지. */
    private boolean marketReceived;
    private boolean analysisReceived;
    private boolean newsReceived;

    /** 저장 파일을 읽어 올린다. 없거나 깨지면 미수신 상태로 둔다. */
    public LocalBoardStore(ObjectMapper mapper, @Value("${kprc.local-board.file:data/local-board.json}") String file) {
        this.mapper = mapper;
        this.file = Path.of(file);
        load();
    }

    /** 공지 수신 여부. */
    public synchronized boolean noticesReceived() {
        return noticesReceived;
    }

    /** 수신된 공지. 받기 전이면 빈 목록. */
    public synchronized List<NoticeItem> notices() {
        return noticesReceived ? notices : List.of();
    }

    /** 카드 수신 여부. */
    public synchronized boolean cardsReceived() {
        return cardsReceived;
    }

    /** 수신된 카드. 받기 전이면 빈 목록. */
    public synchronized List<LocalCard> cards() {
        return cardsReceived ? cards : List.of();
    }

    /** 시황 수신 여부. */
    public synchronized boolean marketReceived() {
        return marketReceived;
    }

    /** 수신된 시황. 받기 전이면 빈 목록. */
    public synchronized List<LocalMarket> markets() {
        return marketReceived ? markets : List.of();
    }

    public synchronized boolean analysisReceived() {
        return analysisReceived;
    }

    public synchronized List<LocalMarket> analyses() {
        return analysisReceived ? analyses : List.of();
    }

    public synchronized boolean newsReceived() {
        return newsReceived;
    }

    public synchronized List<LocalMarket> news() {
        return newsReceived ? news : List.of();
    }

    /** 공지 전체를 교체하고 파일에 저장한다. */
    public synchronized void replaceNotices(List<NoticeItem> items) {
        notices = List.copyOf(items);
        noticesReceived = true;
        save();
    }

    /** 카드 전체를 교체하고 파일에 저장한다. */
    public synchronized void replaceCards(List<LocalCard> items) {
        cards = List.copyOf(items);
        cardsReceived = true;
        save();
    }

    /** 시황을 교체하고 파일에 저장한다. */
    public synchronized void replaceMarket(List<LocalMarket> items) {
        markets = List.copyOf(items);
        marketReceived = true;
        save();
    }

    public synchronized void replaceAnalysis(List<LocalMarket> items) {
        analyses = List.copyOf(items);
        analysisReceived = true;
        save();
    }

    public synchronized void replaceNews(List<LocalMarket> items) {
        news = List.copyOf(items);
        newsReceived = true;
        save();
    }

    /** 저장 파일을 읽는다. 없거나 깨지면 미수신·빈 목록으로 둔다. */
    private void load() {
        notices = List.of();
        cards = List.of();
        markets = List.of();
        analyses = List.of();
        news = List.of();
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            JsonNode root = mapper.readTree(Files.readString(file));
            if (root.path("noticesReceived").asBoolean(false)) {
                notices = LocalBoardJson.notices(root.path("notices"));
                noticesReceived = true;
            }
            if (root.path("cardsReceived").asBoolean(false)) {
                cards = LocalBoardJson.cards(root.path("cards"));
                cardsReceived = true;
            }
            if (root.path("marketReceived").asBoolean(false)) {
                markets = LocalBoardJson.markets(root.path("market"));
                marketReceived = true;
            }
            if (root.path("analysisReceived").asBoolean(false)) {
                analyses = LocalBoardJson.contents(root.path("analysis"));
                analysisReceived = true;
            }
            if (root.path("newsReceived").asBoolean(false)) {
                news = LocalBoardJson.contents(root.path("news"));
                newsReceived = true;
            }
        } catch (IOException | LocalBoardFormatException ex) {
            notices = List.of();
            cards = List.of();
            markets = List.of();
            analyses = List.of();
            news = List.of();
            noticesReceived = false;
            cardsReceived = false;
            marketReceived = false;
            analysisReceived = false;
            newsReceived = false;
        }
    }

    /** 임시 파일에 쓴 뒤 원본을 교체한다. 원자적 이동이 안 되면 일반 이동으로 재시도한다. */
    private void save() {
        ObjectNode root = mapper.createObjectNode();
        root.put("noticesReceived", noticesReceived);
        root.put("cardsReceived", cardsReceived);
        root.put("marketReceived", marketReceived);
        root.put("analysisReceived", analysisReceived);
        root.put("newsReceived", newsReceived);
        root.set("notices", mapper.valueToTree(noticesReceived ? notices : List.of()));
        root.set("cards", mapper.valueToTree(cardsReceived ? cards : List.of()));
        root.set("market", mapper.valueToTree(marketReceived ? markets : List.of()));
        root.set("analysis", mapper.valueToTree(analysisReceived ? analyses : List.of()));
        root.set("news", mapper.valueToTree(newsReceived ? news : List.of()));
        try {
            Files.createDirectories(file.getParent() == null ? Path.of(".") : file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, mapper.writeValueAsString(root));
            try {
                Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomic) {
                Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("로컬 게시판 저장에 실패했습니다.", ex);
        }
    }
}
