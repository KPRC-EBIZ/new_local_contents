package kr.or.kprc.local.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import kr.or.kprc.local.webdb.WebDbProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "file.upload-dir=target/test-board-upload",
        "file.inform-dir=target/test-inform",
        "file.cardnews-dir=target/test-cardnews",
        "kprc.web-db.erp-public-url="
})
class UploadImageResourceTest {

    private static final byte[] JPG = {1, 2, 3};
    private static final Path ROOT = Path.of("target", "test-board-upload");
    private static final Path INFORM = Path.of("target", "test-inform");
    private static final Path CARDNEWS = Path.of("target", "test-cardnews");

    @LocalServerPort int port;
    @Autowired WebDbProperties webDb;

    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void writeFiles() throws Exception {
        Path sub = ROOT.resolve("BO001");
        Files.createDirectories(sub);
        Files.write(sub.resolve("a.jpg"), JPG);
        Files.write(sub.resolve("b.JPG"), JPG);
        Files.write(sub.resolve("a.pdf"), new byte[] {4});
        Files.write(sub.resolve("a.svg"), new byte[] {5});
        Files.write(sub.resolve("noext"), new byte[] {6});
        Files.write(ROOT.resolve("a.jpg"), JPG);
        Files.createDirectories(INFORM);
        Files.createDirectories(CARDNEWS);
        Files.write(INFORM.resolve("notice.webp"), JPG);
        Files.write(INFORM.resolve("notice.pdf"), new byte[] {4});
        Files.write(CARDNEWS.resolve("card.png"), JPG);
        Files.write(CARDNEWS.resolve("card.svg"), new byte[] {5});
        Files.createDirectories(ROOT.resolve("BO015"));
        Files.write(ROOT.resolve("BO015").resolve("legacy.jpg"), JPG);
    }

    @Test
    void blankPublicUrlBindsAndUploadFolderServesImagesOnly() throws Exception {
        assertThat(webDb.getErpPublicUrl()).isEmpty();

        assertThat(UploadResourceConfig.allowedUploadImage(
                "/assets/images/upload/BO001/../a.jpg", "a.jpg")).isFalse();
        assertThat(UploadResourceConfig.allowedUploadImage(
                "/assets/images/upload/%2e%2e/a.jpg", "a.jpg")).isFalse();
        assertThat(UploadResourceConfig.allowedUploadImage(
                "/assets/images/upload/BO001/a.jpg.", "BO001/a.jpg")).isFalse();
        assertThat(UploadResourceConfig.allowedUploadImage(
                "/assets/images/upload/BO001/a.jpg ", "BO001/a.jpg")).isFalse();

        HttpResponse<byte[]> jpg = get("/assets/images/upload/BO001/a.jpg");
        assertThat(jpg.statusCode()).isEqualTo(200);
        assertThat(jpg.body()).isEqualTo(JPG);
        HttpResponse<byte[]> intranet = get("/intranet/assets/images/upload/BO001/a.jpg");
        assertThat(intranet.statusCode()).isEqualTo(200);
        assertThat(intranet.body()).isEqualTo(JPG);
        assertThat(get("/assets/images/upload/BO001/b.JPG").statusCode()).isEqualTo(200);
        assertThat(get("/assets/images/upload/BO001/a.pdf").statusCode()).isEqualTo(404);
        assertThat(get("/assets/images/upload/BO001/a.svg").statusCode()).isEqualTo(404);
        assertThat(get("/assets/images/upload/BO001/noext").statusCode()).isEqualTo(404);
        assertThat(rawStatus("/assets/images/upload/BO001/a.jpg%2e")).isIn(400, 404);
        assertThat(rawStatus("/assets/images/upload/BO001/../a.jpg")).isIn(400, 404);
        assertThat(rawStatus("/assets/images/upload/%2e%2e/a.jpg")).isIn(400, 404);
        assertThat(rawStatus("/assets/images/upload/BO001/a.jpg.")).isIn(400, 404);

        HttpResponse<byte[]> notice = get("/assets/images/upload/BO015/notice.webp");
        assertThat(notice.statusCode()).isEqualTo(200);
        assertThat(notice.body()).isEqualTo(JPG);
        assertThat(get("/intranet/assets/images/upload/BO015/notice.webp").statusCode()).isEqualTo(200);
        assertThat(get("/assets/images/upload/BO015/notice.pdf").statusCode()).isEqualTo(404);
        assertThat(get("/assets/images/upload/BO015/legacy.jpg").statusCode()).isEqualTo(404);

        HttpResponse<byte[]> card = get("/assets/images/upload/BO014/card.png");
        assertThat(card.statusCode()).isEqualTo(200);
        assertThat(card.body()).isEqualTo(JPG);
        assertThat(get("/intranet/assets/images/upload/BO014/card.png").statusCode()).isEqualTo(200);
        assertThat(get("/assets/images/upload/BO014/card.svg").statusCode()).isEqualTo(404);
        assertThat(get("/assets/images/upload/BO014/noext").statusCode()).isEqualTo(404);
    }

    private HttpResponse<byte[]> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }

    private int rawStatus(String path) throws Exception {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            String raw = "GET " + path + " HTTP/1.1\r\nHost: 127.0.0.1:" + port + "\r\nConnection: close\r\n\r\n";
            socket.getOutputStream().write(raw.getBytes(StandardCharsets.US_ASCII));
            socket.shutdownOutput();
            String response = new String(socket.getInputStream().readAllBytes(), StandardCharsets.ISO_8859_1);
            int lineEnd = response.indexOf('\r');
            String statusLine = lineEnd < 0 ? response : response.substring(0, lineEnd);
            return Integer.parseInt(statusLine.split(" ")[1]);
        }
    }
}
