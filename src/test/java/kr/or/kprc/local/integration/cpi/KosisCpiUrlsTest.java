package kr.or.kprc.local.integration.cpi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;

class KosisCpiUrlsTest {

    @Test
    void requestKeepsKeyOnServerUriAndRedactsIt() {
        URI uri = KosisCpiUrls.requestUri("", "secret-key");
        assertThat(uri.toString()).contains("apiKey=secret-key");
        assertThat(uri.getHost()).isEqualTo("kosis.kr");
        assertThat(KosisCpiUrls.redacted(uri)).doesNotContain("secret-key").contains("apiKey=***");
    }

    @Test
    void screenUriAsksForFourRegionsAndAYearOfHistory() {
        URI uri = KosisCpiUrls.screenUri(
                "https://kosis.kr/openapi/Param/statisticsParameterData.do?method=getList"
                        + "&apiKey=secret-key&objL1=T10&objL2=00&itmId=T&newEstPrdCnt=3&orgId=101&tblId=DT_1J22002",
                "");
        assertThat(uri.getRawQuery()).contains("T12").contains("T17").contains("T90").contains("newEstPrdCnt=16");
        assertThat(KosisCpiUrls.redacted(uri)).doesNotContain("secret-key");
    }

    @Test
    void viewComputesMomAndYoyFromIndex() {
        var view = KosisCpiView.build(List.of(
                new KosisCpiView.Point("T12", "202510", "50"),
                new KosisCpiView.Point("T12", "202511", "100"),
                new KosisCpiView.Point("T12", "202610", "100"),
                new KosisCpiView.Point("T12", "202611", "101"),
                new KosisCpiView.Point("T10", "202611", "120.4")), "2020＝100");
        assertThat(view).isNotNull();
        assertThat(view.get("pill")).isEqualTo("2026년 11월 · 2020=100");
        @SuppressWarnings("unchecked")
        var headline = (java.util.Map<String, Object>) view.get("headline");
        assertThat(headline.get("index")).isEqualTo("101");
        assertThat(headline.get("mom")).isEqualTo(1.0);
        assertThat(headline.get("yoy")).isEqualTo(1.0);
        assertThat(headline.get("prevYoy")).isEqualTo(100.0);
    }

    @Test
    void rejectsNonKosisHost() {
        assertThatThrownBy(() -> KosisCpiUrls.requestUri("https://example.com/statisticsData.do?apiKey=x", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
