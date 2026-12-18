package kr.or.kprc.local.board.web;

import kr.or.kprc.local.board.LocalBoardFormatException;
import kr.or.kprc.local.board.LocalBoardJson;
import kr.or.kprc.local.board.LocalBoardStore;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

/** 공지·카드 JSON을 받아 저장하는 수신 API. */
@RestController
public class LocalBoardController {

    private final LocalBoardStore store;

    /** 저장소를 주입한다. */
    public LocalBoardController(LocalBoardStore store) {
        this.store = store;
    }

    /** 공지 배열을 저장하고 본문 없이 204를 돌려준다. */
    @PostMapping(path = "/api/local-notices", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> notices(@RequestBody JsonNode body) {
        store.replaceNotices(LocalBoardJson.notices(body));
        return ResponseEntity.noContent().build();
    }

    /** 카드 배열을 저장하고 본문 없이 204를 돌려준다. */
    @PostMapping(path = "/api/local-cards", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> cards(@RequestBody JsonNode body) {
        store.replaceCards(LocalBoardJson.cards(body));
        return ResponseEntity.noContent().build();
    }

    /** JSON 형식 오류면 400을 돌려준다. */
    @ExceptionHandler(LocalBoardFormatException.class)
    public ResponseEntity<Void> badFormat() {
        return ResponseEntity.badRequest().build();
    }
}
