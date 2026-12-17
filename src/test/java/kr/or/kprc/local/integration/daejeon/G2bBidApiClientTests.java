package kr.or.kprc.local.integration.daejeon;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class G2bBidApiClientTests {

    @Test
    void matchesThirtyFiveMunicipalitiesAndAffiliates() {
        assertThat(G2bBidApiClient.matchAgency("대전광역시")).isNotNull()
                .extracting(G2bBidApiClient.Match::region, G2bBidApiClient.Match::district)
                .containsExactly("대전", "대전광역시");
        assertThat(G2bBidApiClient.matchAgency("대전광역시 유성구")).isNotNull()
                .extracting(G2bBidApiClient.Match::region, G2bBidApiClient.Match::district)
                .containsExactly("대전", "대전 유성구");
        assertThat(G2bBidApiClient.matchAgency("대전광역시 상수도사업본부")).isNotNull()
                .extracting(G2bBidApiClient.Match::region)
                .isEqualTo("대전");
        assertThat(G2bBidApiClient.matchAgency("충청남도 천안시")).isNotNull()
                .extracting(G2bBidApiClient.Match::region, G2bBidApiClient.Match::district)
                .containsExactly("충남", "충남 천안시");
        assertThat(G2bBidApiClient.matchAgency("충청북도 청주시")).isNotNull()
                .extracting(G2bBidApiClient.Match::region)
                .isEqualTo("충북");
        assertThat(G2bBidApiClient.matchAgency("세종특별자치시")).isNotNull()
                .extracting(G2bBidApiClient.Match::region)
                .isEqualTo("세종");
    }

    @Test
    void excludesAttachedOtherAgencies() {
        assertThat(G2bBidApiClient.matchAgency("충청남도교육청")).isNull();
        assertThat(G2bBidApiClient.matchAgency("대전광역시교육청")).isNull();
        assertThat(G2bBidApiClient.matchAgency("부산광역시")).isNull();
        assertThat(G2bBidApiClient.matchAgency("")).isNull();
        assertThat(G2bBidApiClient.matchAgency(null)).isNull();
    }
}
