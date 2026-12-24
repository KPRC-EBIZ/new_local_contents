package kr.or.kprc.local.integration.g2b;

import static kr.or.kprc.local.integration.g2b.BranchBidCatalog.matchAgency;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class BranchBidCatalogTests {
    @Test
    void keepsOfficialNamesAndAcceptsShortNames() {
        for (var branch : BranchBidCatalog.BRANCHES.values()) {
            for (var target : branch.targets()) {
                assertThat(matchAgency(target.top()).key()).isEqualTo(target.key());
                assertThat(matchAgency(target.region() + " 사업소").key()).isEqualTo(target.key());
            }
        }
        assertThat(matchAgency("세종시 상하수도사업소").region()).isEqualTo("세종");
        assertThat(matchAgency("충남 천안시 보건소").district()).isEqualTo("천안시");
        assertThat(matchAgency("천안시 보건소").region()).isEqualTo("충남");
        assertThat(matchAgency("전라북도 전주시").region()).isEqualTo("전북");
        assertThat(matchAgency("부산 강서구").district()).isEqualTo("강서구");
    }

    @Test
    void rejectsAmbiguousOrAttachedNames() {
        for (String name : new String[]{"중구", "동구 보건소", "고성군", "강서구", "광주시", "충청남도교육청", "세종시립도서관"}) {
            assertThat(matchAgency(name)).as(name).isNull();
        }
    }

    @Test
    void prefersDemandAgencyAcrossBranches() {
        var notice = new ObjectMapper().createObjectNode().put("ntceInsttNm", "부산시");
        assertThat(BranchG2bBidClient.matchNotice(notice).region()).isEqualTo("부산");
        notice.put("dminsttNm", "천안시");
        assertThat(BranchG2bBidClient.matchNotice(notice).region()).isEqualTo("충남");
    }
}
