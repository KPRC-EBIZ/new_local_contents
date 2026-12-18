package kr.or.kprc.local.board;

import static org.assertj.core.api.Assertions.assertThat;

import kr.or.kprc.local.common.config.InternalTokenFilter;
import kr.or.kprc.local.common.feed.ScreenFeedService;
import kr.or.kprc.local.notice.dto.NoticeItem;
import kr.or.kprc.local.notice.service.NoticeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "kprc.local-board.file=target/test-local-board.json",
        "kprc.internal.token=test-token"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LocalBoardApiTests {

    @LocalServerPort int port;
    @Autowired NoticeService notices;
    @Autowired ScreenFeedService feed;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void intranetPayloadReplacesNoticeAndCardFeed() throws Exception {
        String noticeImage = "http://localhost:5050/intranet/assets/images/upload/notice.jpg";
        assertThat(post("/api/local-notices",
                "[{\"br\":\"DGB\",\"title\":\"공지 제목\",\"date\":\"2026.12.09\",\"image\":\"" + noticeImage + "\"}]",
                "test-token")).isEqualTo(204);
        assertThat(post("/api/local-notices",
                "[{\"br\":\"\",\"title\":\"숫자\",\"date\":20261209}]",
                "test-token")).isEqualTo(400);
        assertThat(notices.findAll()).containsExactly(new NoticeItem("DGB", "공지 제목", "2026.12.09", noticeImage));

        String image = "http://localhost:5050/intranet/assets/images/upload/file.jpg";
        assertThat(post("/api/local-cards",
                "[{\"br\":\"\",\"title\":\"카드 제목\",\"date\":\"2026.12.09\",\"img\":\"" + image + "\"}]",
                "test-token")).isEqualTo(204);

        String json = feed.json();
        assertThat(json).contains("\"localNoticesReceived\":true");
        assertThat(json).contains("\"localCardsReceived\":true");
        assertThat(json).contains("\"title\":\"공지 제목\"");
        assertThat(json).contains("\"date\":\"2026.12.09\"");
        assertThat(json).contains("\"image\":\"" + noticeImage + "\"");
        assertThat(json).contains("\"img\":\"" + image + "\"");
        assertThat(json).contains("\"posterCards\":[]");
        assertThat(json).contains("\"posters\":{}");
    }

    @Test
    void rejectsBoardPushWithoutToken() throws Exception {
        assertThat(post("/api/local-notices", "[]", null)).isEqualTo(401);
        assertThat(post("/api/local-notices", "[]", "wrong")).isEqualTo(401);
        assertThat(post("/internal/bids/collect/daejeon", "", null)).isEqualTo(401);
    }

    private int post(String path, String json, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .POST(HttpRequest.BodyPublishers.ofString(json == null ? "" : json));
        if (token != null) {
            builder.header(InternalTokenFilter.HEADER, token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }
}
