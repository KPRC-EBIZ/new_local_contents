package kr.or.kprc.local.integration.g2b;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "kprc.local-board.file=target/test-example-local-board.json")
class BranchBidCollectPropertiesTests {

    @Autowired BranchBidCollectProperties properties;

    @Test
    void bindsBranchCronsFromCollectPrefix() {
        assertThat(properties.getBranches().get("daejeon").getCron()).isEqualTo("0 30 6,13 * * *");
        assertThat(properties.getBranches().get("busan").getCron()).isEqualTo("0 35 6,13 * * *");
        assertThat(properties.getBranches().get("daegu").getCron()).isEqualTo("0 40 6,13 * * *");
        assertThat(properties.getBranches().get("gwangju").getCron()).isEqualTo("0 45 6,13 * * *");
    }
}
