package kr.or.kprc.local.integration.daejeon;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import kr.or.kprc.local.integration.api.ApiStatus;
import kr.or.kprc.local.integration.api.DaejeonBidClient;
import kr.or.kprc.local.integration.api.DaejeonTopicClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.util.FileCopyUtils;

@SpringBootTest
@TestPropertySource(properties = {
        "kprc.local-board.file=target/test-example-local-board.json",
        "kprc.daejeon.collect.enabled=false",
        "kprc.daejeon.collect.run-on-startup=false",
        "kprc.snapshot.dir=target/test-daejeon-snapshots"
})
class DaejeonSnapshotClientTests {

    @Autowired DaejeonBidClient bids;
    @Autowired DaejeonTopicClient topics;

    @BeforeEach
    void seed() throws Exception {
        Path dir = Path.of("target/test-daejeon-snapshots/daejeon");
        Files.createDirectories(dir);
        FileCopyUtils.copy(
                new ClassPathResource("fixtures/daejeon/bids.json").getInputStream(),
                Files.newOutputStream(dir.resolve("bids.json")));
        FileCopyUtils.copy(
                new ClassPathResource("fixtures/daejeon/tour.json").getInputStream(),
                Files.newOutputStream(dir.resolve("tour.json")));
    }

    @Test
    void readsBidAndTourSnapshots() {
        assertThat(bids.bids().status()).isEqualTo(ApiStatus.OK);
        assertThat(bids.bids().body()).isNotEmpty();
        assertThat(topics.topics().status()).isEqualTo(ApiStatus.OK);
        assertThat(topics.topics().body()).containsKeys("places", "festivals");
    }
}
