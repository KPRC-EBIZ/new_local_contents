package kr.or.kprc.local;

import static org.assertj.core.api.Assertions.assertThat;

import kr.or.kprc.local.common.web.ShellRoutes;
import kr.or.kprc.local.integration.api.ApiStatus;
import kr.or.kprc.local.integration.api.MaterialNewsClient;
import kr.or.kprc.local.notice.service.NoticeService;
import kr.or.kprc.local.price.service.PriceService;
import kr.or.kprc.local.support.ArchivedFixtureReader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "kprc.local-board.file=target/test-example-local-board.json")
class LocalContentApplicationTests {

    @Autowired NoticeService notices;
    @Autowired PriceService prices;
    @Autowired MaterialNewsClient materialNews;

    @Test
    void runtimeServesRepresentativeExamples() {
        assertThat(notices.findAll()).hasSize(4);
        assertThat(notices.findAll()).allMatch(item -> "DB 연동 전".equals(item.title()));
        assertThat(notices.findByIndex(0)).isPresent();
        assertThat(notices.findByIndex(4)).isEmpty();
        assertThat(prices.workbook().isArray()).isTrue();
        assertThat(prices.workbookItems()).containsExactly("rebar", "remicon", "ascon", "scrap");
        assertThat(prices.workbook().get(0).path("values").get(0).get(0).asInt()).isZero();
        assertThat(materialNews.relatedNews("rebar").status()).isEqualTo(ApiStatus.NOT_CONNECTED);
    }

    @Test
    void archivedFixturesRemainAvailableToTestsOnly() {
        ArchivedFixtureReader archived = new ArchivedFixtureReader();
        assertThat(archived.notices()).hasSize(4);
        assertThat(archived.prices()).extracting(node -> node.path("id").asString())
                .containsExactly("rebar", "remicon", "ascon", "scrap");
    }

    @Test
    void routesMatchOriginalHashKeys() {
        assertThat(ShellRoutes.toRouteKey("/")).isEqualTo("home");
        assertThat(ShellRoutes.toRouteKey("/prices/trend/rebar")).isEqualTo("test-rebar");
        assertThat(ShellRoutes.toRouteKey("/analysis/rebar/news")).isEqualTo("analysis-rebar-news");
        assertThat(ShellRoutes.toRouteKey("/notices/1")).isEqualTo("notice-1");
        assertThat(ShellRoutes.toRouteKey("/branches/busan/market")).isEqualTo("busan-market");
        assertThat(ShellRoutes.toRouteKey("/branches/unknown")).isNull();
    }
}
