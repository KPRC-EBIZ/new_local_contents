import java.io.InputStream;import java.net.*;import java.net.http.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;import java.time.Duration;import java.util.Properties;
public class DumpAreaCode {
  public static void main(String[] a) throws Exception {
    Properties f=new Properties(); try(InputStream in=Files.newInputStream(Path.of("src/main/resources/application-local.properties"))){f.load(in);} 
    String key=URLEncoder.encode(f.getProperty("kprc.daejeon.collect.service-key","").trim(),StandardCharsets.UTF_8);
    String url="https://apis.data.go.kr/B551011/KorService2/areaCode2?serviceKey="+key+"&numOfRows=50&pageNo=1&MobileOS=ETC&MobileApp=KPRCDaejeon&_type=json";
    String body=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build().send(HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofSeconds(40)).build(),HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
    System.out.println(body.length()>2000?body.substring(0,2000):body);
  }
}
