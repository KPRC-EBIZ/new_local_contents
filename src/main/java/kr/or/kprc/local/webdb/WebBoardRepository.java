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

@Repository
@ConditionalOnProperty(prefix = "kprc.web-db", name = "enabled", havingValue = "true")
public class WebBoardRepository {

    static final String NOTICE_BOARD_ID = "BO015";
    static final String CARD_BOARD_ID = "BO014";

    private static final String SELECT = """
            SELECT POST_ID, POST_CATEGORY_CD, POST_TITLE, POST_BODY, POST_DISPLAY_DT, CREATED_DT
            FROM COMMON_POST
            WHERE BOARD_ID = ?
              AND NVL(IS_DELETED, 'N') <> 'Y'
            ORDER BY CREATED_DT DESC, POST_ID DESC
            """;

    private final JdbcTemplate jdbc;

    public WebBoardRepository(@Qualifier("webJdbcTemplate") JdbcTemplate webJdbcTemplate) {
        this.jdbc = webJdbcTemplate;
    }

    public List<WebBoardPost> findVisible(String boardId) {
        return jdbc.query(SELECT, (rs, rowNum) -> map(rs), boardId);
    }

    private static WebBoardPost map(ResultSet rs) throws SQLException {
        return new WebBoardPost(
                rs.getString("POST_ID"),
                rs.getString("POST_CATEGORY_CD"),
                rs.getString("POST_TITLE"),
                rs.getString("POST_BODY"),
                toLocalDate(rs.getObject("POST_DISPLAY_DT")),
                toDate(rs.getObject("CREATED_DT")));
    }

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
