package kr.or.kprc.local.webdb;

import java.time.LocalDate;
import java.util.Date;

record WebBoardPost(
        String postId,
        String categoryCd,
        String title,
        String body,
        LocalDate displayDt,
        Date createdDt
) {
}
