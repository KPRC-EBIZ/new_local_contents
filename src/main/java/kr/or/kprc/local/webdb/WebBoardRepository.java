package kr.or.kprc.local.webdb;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** WEB DB COMMON_POST에서 삭제되지 않은 공개 글을 읽는다. web-db가 켜져 있을 때만 빈으로 등록된다. */
@Repository
@ConditionalOnProperty(prefix = "kprc.web-db", name = "enabled", havingValue = "true")
public class WebBoardRepository {

    /** 공지 게시판 ID. */
    static final String NOTICE_BOARD_ID = "BO015";
    /** 카드뉴스 게시판 ID. */
    static final String CARD_BOARD_ID = "BO014";

    static final String SELECT = """
            SELECT POST_ID, POST_CATEGORY_CD, POST_TITLE, POST_BODY, POST_DISPLAY_DT, CREATED_DT
            FROM COMMON_POST
            WHERE BOARD_ID = ?
              AND NVL(IS_DELETED, 'N') <> 'Y'
              AND POST_PRIVATE_YN = 'N'
            ORDER BY CREATED_DT DESC, POST_ID DESC
            """;

    private final JdbcTemplate jdbc;

    /** WEB DB용 JdbcTemplate을 받는다. */
    public WebBoardRepository(@Qualifier("webJdbcTemplate") JdbcTemplate webJdbcTemplate) {
        this.jdbc = webJdbcTemplate;
    }

    /** 게시판의 미삭제 공개 글을 최신순으로 조회한다. */
    public List<WebBoardPost> findVisible(String boardId) {
        return jdbc.query(SELECT, (rs, rowNum) -> map(rs), boardId);
    }

    /** 한 행을 게시글 객체로 옮긴다. */
    private static WebBoardPost map(ResultSet rs) throws SQLException {
        return new WebBoardPost(
                rs.getString("POST_ID"),
                rs.getString("POST_CATEGORY_CD"),
                rs.getString("POST_TITLE"),
                rs.getString("POST_BODY"),
                toLocalDate(rs.getObject("POST_DISPLAY_DT")),
                toDate(rs.getObject("CREATED_DT")));
    }

    /** JDBC가 준 날짜 값을 LocalDate로 맞춘다. 모르면 null. */
    private static LocalDate toLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().toLocalDate();
        }
        if (value instanceof java.util.Date date) {
            return new Date(date.getTime()).toLocalDate();
        }
        return null;
    }

    /** JDBC가 준 작성일을 java.util.Date로 맞춘다. 모르면 null. */
    private static java.util.Date toDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof java.util.Date date) {
            return date;
        }
        if (value instanceof LocalDate localDate) {
            return Date.valueOf(localDate);
        }
        return null;
    }
}
