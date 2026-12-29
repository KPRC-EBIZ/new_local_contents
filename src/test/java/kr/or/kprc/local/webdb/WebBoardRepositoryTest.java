package kr.or.kprc.local.webdb;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WebBoardRepositoryTest {

    @Test
    void visibleQueryKeepsOnlyPublicPosts() {
        assertThat(WebBoardRepository.SELECT).contains("BOARD_ID = ?");
        assertThat(WebBoardRepository.SELECT).contains("POST_PRIVATE_YN = 'N'");
        assertThat(WebBoardRepository.SELECT).doesNotContain("NVL(POST_PRIVATE_YN");
        assertThat(WebBoardRepository.NOTICE_BOARD_ID).isEqualTo("BO015");
        assertThat(WebBoardRepository.CARD_BOARD_ID).isEqualTo("BO014");
    }
}
