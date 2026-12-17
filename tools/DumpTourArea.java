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

/** areaBasedList2 raw totalCount / cpyrhtDivCd 분포 확인용 */
public class DumpTourArea {
    public static void main(String[] args) throws Exception {
        Properties file = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application-local.properties"))) {
            file.load(in);
        }
        String key = file.getProperty("kprc.daejeon.collect.service-key", "").trim();
        String enc = URLEncoder.encode(key, StandardCharsets.UTF_8);
        String area = args.length > 0 ? args[0] : "3";
        String ctype = args.length > 1 ? args[1] : "12";
        String arrange = args.length > 2 ? args[2] : "A";
        String url = "https://apis.data.go.kr/B551011/KorService2/areaBasedList2"
                + "?serviceKey=" + enc
                + "&numOfRows=100&pageNo=1&MobileOS=ETC&MobileApp=KPRCDaejeon&_type=json"
                + "&arrange=" + arrange + "&contentTypeId=" + ctype + "&areaCode=" + area;
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofSeconds(40)).build();
        String body = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
        System.out.println("arrange=" + arrange + " area=" + area + " ctype=" + ctype);
        System.out.println("len=" + body.length());
        int tc = body.indexOf("\"totalCount\"");
        if (tc >= 0) {
            System.out.println(body.substring(tc, Math.min(body.length(), tc + 40)));
        }
        int type1 = count(body, "\"cpyrhtDivCd\":\"Type1\"");
        int type3 = count(body, "\"cpyrhtDivCd\":\"Type3\"");
        int empty = count(body, "\"cpyrhtDivCd\":\"\"");
        int imgs = count(body, "\"firstimage\":\"http");
        System.out.println("type1=" + type1 + " type3=" + type3 + " emptyLic=" + empty + " firstimage=" + imgs);
        if (body.contains("\"resultMsg\"")) {
            int i = body.indexOf("\"resultMsg\"");
            System.out.println(body.substring(i, Math.min(body.length(), i + 80)));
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
