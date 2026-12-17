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

@RestController
public class LocalBoardController {

    private final LocalBoardStore store;

    public LocalBoardController(LocalBoardStore store) {
        this.store = store;
    }

    @PostMapping(path = "/api/local-notices", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> notices(@RequestBody JsonNode body) {
        store.replaceNotices(LocalBoardJson.notices(body));
        return ResponseEntity.noContent().build();
    }

    @PostMapping(path = "/api/local-cards", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> cards(@RequestBody JsonNode body) {
        store.replaceCards(LocalBoardJson.cards(body));
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(LocalBoardFormatException.class)
    public ResponseEntity<Void> badFormat() {
        return ResponseEntity.badRequest().build();
    }
}
