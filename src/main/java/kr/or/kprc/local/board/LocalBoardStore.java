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

/** 수신한 공지·카드를 메모리에 두고 JSON 파일로 남긴다. */
@Component
public class LocalBoardStore {

    private final ObjectMapper mapper;
    /** 저장 파일. 기본 경로는 data/local-board.json. */
    private final Path file;
    private List<NoticeItem> notices;
    private List<LocalCard> cards;
    /** 공지를 한 번이라도 받았는지. 아니면 빈 목록을 돌려준다. */
    private boolean noticesReceived;
    /** 카드를 한 번이라도 받았는지. 아니면 빈 목록을 돌려준다. */
    private boolean cardsReceived;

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

    /** 저장 파일을 읽는다. 없거나 깨지면 미수신·빈 목록으로 둔다. */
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

    /** 임시 파일에 쓴 뒤 원본을 교체한다. 원자적 이동이 안 되면 일반 이동으로 재시도한다. */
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
