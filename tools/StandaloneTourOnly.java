import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import kr.or.kprc.local.integration.daejeon.DaejeonCollectProperties;
import kr.or.kprc.local.integration.daejeon.TourApiClient;
import kr.or.kprc.local.integration.snapshot.SnapshotProperties;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import tools.jackson.databind.json.JsonMapper;

/** TourAPI만 재수집해 data/daejeon/tour.json을 갱신한다. */
public class StandaloneTourOnly {
    public static void main(String[] args) throws Exception {
        Properties file = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application-local.properties"))) {
            file.load(in);
        }

        DaejeonCollectProperties props = new DaejeonCollectProperties();
        props.setServiceKey(file.getProperty("kprc.daejeon.collect.service-key", ""));
        props.getTour().setEnabled(true);

        SnapshotProperties snapProps = new SnapshotProperties();
        snapProps.setDir(file.getProperty("kprc.snapshot.dir", "data"));
        JsonMapper mapper = JsonMapper.builder().build();
        SnapshotStore store = new SnapshotStore(snapProps, mapper);
        TourApiClient tour = new TourApiClient(props, mapper);

        Map<String, Object> snap = tour.fetchTourSnapshot(props.getServiceKey());
        store.write("daejeon/tour.json", snap);

        int places = ((java.util.List<?>) snap.get("places")).size();
        long withImg = ((java.util.List<?>) snap.get("places")).stream()
                .filter(x -> {
                    Object img = ((Map<?, ?>) x).get("image");
                    return img instanceof String s && !s.isBlank();
                })
                .count();
        System.out.println("OK places=" + places + " type1Images=" + withImg
                + " updatedAt=" + snap.get("updatedAt"));
    }
}
