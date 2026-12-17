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

public class DumpTourSearch {
    public static void main(String[] args) throws Exception {
        Properties file = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application-local.properties"))) {
            file.load(in);
        }
        String key = URLEncoder.encode(file.getProperty("kprc.daejeon.collect.service-key", "").trim(), StandardCharsets.UTF_8);
        String keyword = URLEncoder.encode(args.length > 0 ? args[0] : "대전", StandardCharsets.UTF_8);
        String ctype = args.length > 1 ? args[1] : "12";
        String url = "https://apis.data.go.kr/B551011/KorService2/searchKeyword2"
                + "?serviceKey=" + key
                + "&numOfRows=20&pageNo=1&MobileOS=ETC&MobileApp=KPRCDaejeon&_type=json"
                + "&arrange=A&keyword=" + keyword + "&contentTypeId=" + ctype;
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
        String body = client.send(
                HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofSeconds(40)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
        System.out.println("keyword=" + (args.length > 0 ? args[0] : "대전") + " ctype=" + ctype + " len=" + body.length());
        int tc = body.indexOf("\"totalCount\"");
        if (tc >= 0) {
            System.out.println(body.substring(tc, Math.min(body.length(), tc + 40)));
        }
        System.out.println("type1=" + count(body, "\"cpyrhtDivCd\":\"Type1\"")
                + " type3=" + count(body, "\"cpyrhtDivCd\":\"Type3\"")
                + " firstimageHttp=" + count(body, "\"firstimage\":\"http\"")
                + " firstimageAny=" + count(body, "\"firstimage\":\""));
        // sample first item fragment
        int item = body.indexOf("\"item\":");
        if (item >= 0) {
            System.out.println(body.substring(item, Math.min(body.length(), item + 700)));
        }
    }

    private static int count(String body, String token) {
        int n = 0;
        for (int i = 0; (i = body.indexOf(token, i)) >= 0; i += token.length()) {
            n++;
        }
        return n;
    }
}
