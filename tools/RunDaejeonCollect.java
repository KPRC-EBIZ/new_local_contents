import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/**
 * 대전 수집을 스프링 없이 돌리려던 자리.
 * 이 파일은 수집을 실행하지 않고 안내만 출력한다.
 * 실제 수집은 켜 둔 앱의 POST /internal/daejeon/collect 를 쓴다.
 */
public class RunDaejeonCollect {
    public static void main(String[] args) throws Exception {
        // 아래 주소로 수동 수집을 호출한다.
        System.out.println("Use: curl -X POST -H \"X-KPRC-Internal-Token: $KPRC_INTERNAL_TOKEN\" http://localhost:8080/internal/daejeon/collect");
    }
}
