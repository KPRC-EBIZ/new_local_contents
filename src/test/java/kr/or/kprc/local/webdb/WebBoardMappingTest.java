package kr.or.kprc.local.webdb;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.jupiter.api.Test;

class WebBoardMappingTest {

    @Test
    void branchCodeKeepsKnownRegionsOnly() {
        assertThat(WebBoardMapping.branchCode("dcc")).isEqualTo("DCC");
        assertThat(WebBoardMapping.branchCode("DGB")).isEqualTo("DGB");
        assertThat(WebBoardMapping.branchCode("BGN")).isEqualTo("BGN");
        assertThat(WebBoardMapping.branchCode("GJL")).isEqualTo("GJL");
        assertThat(WebBoardMapping.branchCode("DJ")).isEmpty();
        assertThat(WebBoardMapping.branchCode("NE")).isEmpty();
        assertThat(WebBoardMapping.branchCode("")).isEmpty();
        assertThat(WebBoardMapping.branchCode(null)).isEmpty();
    }

    @Test
    void displayDatePrefersPostDisplayDt() {
        assertThat(WebBoardMapping.displayDate(LocalDate.of(2026, 10, 7), null)).isEqualTo("2026.10.07");
        Date created = new GregorianCalendar(2026, 7, 5).getTime();
        assertThat(WebBoardMapping.displayDate(null, created)).isEqualTo("2026.08.05");
        assertThat(WebBoardMapping.displayDate(null, null)).isEmpty();
    }

    @Test
    void firstImageUrlResolvesAbsoluteAndRelativeSources() {
        assertThat(WebBoardMapping.firstImageUrl(
                "<p><img src=\"https://cdn.example/a.jpg\"></p>",
                "http://localhost:5050")).isEqualTo("https://cdn.example/a.jpg");
        assertThat(WebBoardMapping.firstImageUrl(
                "<div><img alt='x' src='/intranet/assets/images/upload/a.webp'></div>",
                "http://localhost:5050"))
                .isEqualTo("http://localhost:5050/intranet/assets/images/upload/a.webp");
        assertThat(WebBoardMapping.firstImageUrl("<p>없음</p>", "http://localhost:5050")).isEmpty();
        assertThat(WebBoardMapping.firstImageUrl(null, "http://localhost:5050")).isEmpty();
    }
}
