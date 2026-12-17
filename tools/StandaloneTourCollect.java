import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import kr.or.kprc.local.integration.daejeon.DaejeonCollectProperties;
import kr.or.kprc.local.integration.daejeon.DaejeonCollectService;
import kr.or.kprc.local.integration.daejeon.G2bBidApiClient;
import kr.or.kprc.local.integration.daejeon.TourApiClient;
import kr.or.kprc.local.integration.snapshot.SnapshotProperties;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import tools.jackson.databind.json.JsonMapper;

/** Collect bids+tour using target/classes without restarting the web app. */
public class StandaloneTourCollect {
    public static void main(String[] args) throws Exception {
        Properties file = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application-local.properties"))) {
            file.load(in);
        }
        Properties base = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application.properties"))) {
            base.load(in);
        }

        DaejeonCollectProperties props = new DaejeonCollectProperties();
        props.setEnabled(true);
        props.setServiceKey(file.getProperty("kprc.daejeon.collect.service-key", ""));
        props.getG2b().setEnabled(true);
        props.getTour().setEnabled(true);
        String days = base.getProperty("kprc.daejeon.collect.g2b.days", "7");
        props.getG2b().setDays(Integer.parseInt(days));

        SnapshotProperties snapProps = new SnapshotProperties();
        snapProps.setDir(file.getProperty("kprc.snapshot.dir", "data"));
        JsonMapper mapper = JsonMapper.builder().build();
        SnapshotStore store = new SnapshotStore(snapProps, mapper);
        DaejeonCollectService service = new DaejeonCollectService(
                props, new G2bBidApiClient(props, mapper), new TourApiClient(props, mapper), store);
        Map<String, Object> result = service.collect();
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
    }
}
