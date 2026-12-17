import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

/** One-off: print COMMON_POST category codes from WEB DB using application-local.properties. */
public class QueryBranchCodes {
    public static void main(String[] args) throws Exception {
        Properties p = loadProps();
        String url = p.getProperty("kprc.web-db.url");
        String user = p.getProperty("kprc.web-db.username");
        String pass = p.getProperty("kprc.web-db.password");
        Class.forName("oracle.jdbc.OracleDriver");
        try (Connection c = DriverManager.getConnection(url, user, pass); Statement st = c.createStatement()) {
            System.out.println("=== BO015 POST_CATEGORY_CD ===");
            try (ResultSet rs = st.executeQuery(
                    "SELECT POST_CATEGORY_CD, COUNT(*) CNT FROM COMMON_POST "
                            + "WHERE BOARD_ID='BO015' AND NVL(IS_DELETED,'N')<>'Y' "
                            + "GROUP BY POST_CATEGORY_CD ORDER BY 1")) {
                while (rs.next()) {
                    System.out.println(rs.getString(1) + "\t" + rs.getLong(2));
                }
            }
            System.out.println("=== ALL BOARDS POST_CATEGORY_CD ===");
            try (ResultSet rs = st.executeQuery(
                    "SELECT BOARD_ID, POST_CATEGORY_CD, COUNT(*) CNT FROM COMMON_POST "
                            + "WHERE NVL(IS_DELETED,'N')<>'Y' "
                            + "GROUP BY BOARD_ID, POST_CATEGORY_CD ORDER BY 1,2")) {
                while (rs.next()) {
                    System.out.println(rs.getString(1) + "\t" + rs.getString(2) + "\t" + rs.getLong(3));
                }
            }
            System.out.println("=== CODE-LIKE TABLES ===");
            try (ResultSet rs = st.executeQuery(
                    "SELECT TABLE_NAME FROM USER_TABLES WHERE "
                            + "UPPER(TABLE_NAME) LIKE '%CODE%' OR UPPER(TABLE_NAME) LIKE '%BRANCH%' "
                            + "OR UPPER(TABLE_NAME) LIKE '%ORG%' OR UPPER(TABLE_NAME) LIKE '%JIHOE%' "
                            + "ORDER BY 1")) {
                while (rs.next()) {
                    System.out.println(rs.getString(1));
                }
            }
            System.out.println("=== SAMPLE BO015 ===");
            try (ResultSet rs = st.executeQuery(
                    "SELECT POST_ID, POST_CATEGORY_CD, SUBSTR(POST_TITLE,1,50) FROM ("
                            + "SELECT POST_ID, POST_CATEGORY_CD, POST_TITLE, CREATED_DT FROM COMMON_POST "
                            + "WHERE BOARD_ID='BO015' AND NVL(IS_DELETED,'N')<>'Y' "
                            + "ORDER BY CREATED_DT DESC) WHERE ROWNUM<=20")) {
                while (rs.next()) {
                    System.out.println(rs.getString(1) + "\t" + rs.getString(2) + "\t" + rs.getString(3));
                }
            }
        }
    }

    private static Properties loadProps() throws IOException {
        Path path = Path.of("src/main/resources/application-local.properties");
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
        }
        return p;
    }
}
