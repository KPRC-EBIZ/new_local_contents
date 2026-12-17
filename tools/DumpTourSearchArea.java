import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

public class DumpTourSearchArea {
    public static void main(String[] args) throws Exception {
        Properties file = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application-local.properties"))) {
            file.load(in);
        }
        String key = URLEncoder.encode(file.getProperty("kprc.daejeon.collect.service-key", "").trim(), StandardCharsets.UTF_8);
        String keyword = URLEncoder.encode("대전", StandardCharsets.UTF_8);
        String url = "https://apis.data.go.kr/B551011/KorService2/searchKeyword2"
                + "?serviceKey=" + key
                + "&numOfRows=20&pageNo=1&MobileOS=ETC&MobileApp=KPRCDaejeon&_type=json"
                + "&arrange=A&keyword=" + keyword + "&contentTypeId=12&areaCode=3";
        String body = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build()
                .send(HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofSeconds(40)).build(),
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
        int tc = body.indexOf("\"totalCount\"");
        System.out.println(tc >= 0 ? body.substring(tc, Math.min(body.length(), tc + 40)) : body);
        System.out.println("type1=" + body.split("\"cpyrhtDivCd\":\"Type1\"", -1).length);
    }
}
