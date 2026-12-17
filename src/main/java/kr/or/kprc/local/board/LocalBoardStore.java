package kr.or.kprc.local.board;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import kr.or.kprc.local.board.dto.LocalCard;
import kr.or.kprc.local.notice.dto.NoticeItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LocalBoardStore {

    private final ObjectMapper mapper;
    private final Path file;
    private List<NoticeItem> notices;
    private List<LocalCard> cards;
    private boolean noticesReceived;
    private boolean cardsReceived;

    public LocalBoardStore(ObjectMapper mapper, @Value("${kprc.local-board.file:data/local-board.json}") String file) {
        this.mapper = mapper;
        this.file = Path.of(file);
        load();
    }

    public synchronized boolean noticesReceived() {
        return noticesReceived;
    }

    public synchronized List<NoticeItem> notices() {
        return noticesReceived ? notices : List.of();
    }

    public synchronized boolean cardsReceived() {
        return cardsReceived;
    }

    public synchronized List<LocalCard> cards() {
        return cardsReceived ? cards : List.of();
    }

    public synchronized void replaceNotices(List<NoticeItem> items) {
        notices = List.copyOf(items);
        noticesReceived = true;
        save();
    }

    public synchronized void replaceCards(List<LocalCard> items) {
        cards = List.copyOf(items);
        cardsReceived = true;
        save();
    }

    private void load() {
        notices = List.of();
        cards = List.of();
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
        } catch (IOException | LocalBoardFormatException ex) {
            notices = List.of();
            cards = List.of();
            noticesReceived = false;
            cardsReceived = false;
        }
    }

    private void save() {
        ObjectNode root = mapper.createObjectNode();
        root.put("noticesReceived", noticesReceived);
        root.put("cardsReceived", cardsReceived);
        root.set("notices", mapper.valueToTree(noticesReceived ? notices : List.of()));
        root.set("cards", mapper.valueToTree(cardsReceived ? cards : List.of()));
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
