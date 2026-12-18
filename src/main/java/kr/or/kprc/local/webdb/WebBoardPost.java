package kr.or.kprc.local.webdb;

import java.time.LocalDate;
import java.util.Date;

/** COMMON_POST 한 행. categoryCd는 지회 분류, displayDt는 화면 표시일, createdDt는 작성 시각. */
record WebBoardPost(
        String postId,
        String categoryCd,
        String title,
        String body,
        LocalDate displayDt,
        Date createdDt
) {
}
