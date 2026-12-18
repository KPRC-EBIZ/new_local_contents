package kr.or.kprc.local.price.regional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Flat;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
public class RegionalPriceRepository {

    private static final String CATEGORIES = sql("categories.sql");
    private static final String TYPES = sql("types.sql");
    private static final String PUBLISHED = sql("prices-published.sql");
    private static final String LEGACY = sql("prices-legacy.sql");
    private static final String LATEST =
            "SELECT MAX(SNAPSHOT_YEAR * 100 + SNAPSHOT_MONTH) FROM CLOSING_PRICE_PRESENTATION WHERE MAIN_ID = ? AND TYPE_ID = ?";

    private final JdbcTemplate jdbc;

    public RegionalPriceRepository(@Qualifier("priceJdbcTemplate") JdbcTemplate priceJdbcTemplate) {
        this.jdbc = priceJdbcTemplate;
    }

    public List<RegionalPriceSheet.Option> categories() {
        return jdbc.query(CATEGORIES, (rs, rowNum) -> new RegionalPriceSheet.Option(rs.getString("MAIN_ID"), rs.getString("MAIN_NAME")));
    }

    public List<RegionalPriceSheet.Option> types(String mainId) {
        return jdbc.query(TYPES, (rs, rowNum) -> new RegionalPriceSheet.Option(rs.getString("TYPE_ID"), rs.getString("TYPE_NAME")), mainId);
    }

    public List<Flat> prices(String mainId, String typeId) {
        Integer latest = jdbc.query(LATEST, rs -> {
            if (!rs.next()) {
                return null;
            }
            Object value = rs.getObject(1);
            if (value == null) {
                return null;
            }
            return ((Number) value).intValue();
        }, mainId, typeId);
        if (latest == null) {
            return List.of();
        }
        RegionalPricePeriod period = RegionalPricePeriod.endingAt(latest);
        List<Flat> rows = new ArrayList<>();
        if (period.hasPublished()) {
            rows.addAll(jdbc.query(
                    PUBLISHED,
                    (rs, rowNum) -> flat(rs),
                    mainId,
                    typeId,
                    period.publishedFromStamp(),
                    period.publishedToStamp()));
        }
        if (period.hasLegacy()) {
            rows.addAll(jdbc.query(
                    LEGACY,
                    (rs, rowNum) -> flat(rs),
                    mainId,
                    typeId,
                    period.legacyFromYm(),
                    period.legacyToYm()));
        }
        return List.copyOf(rows);
    }

    private static Flat flat(ResultSet rs) throws SQLException {
        return new Flat(
                rs.getString("SNAPSHOT_ID"),
                rs.getInt("SNAPSHOT_YEAR"),
                rs.getInt("SNAPSHOT_MONTH"),
                rs.getInt("VERSION"),
                rs.getString("PROD_ID"),
                rs.getString("SALE_COND_ID"),
                rs.getString("ITEM_NAME"),
                rs.getString("VENDOR_NAME"),
                rs.getString("MODEL_NAME"),
                rs.getString("SPEC"),
                rs.getString("UNIT"),
                rs.getString("PAGE_NO"),
                rs.getString("REGION_ID"),
                rs.getString("REGION_NAME"),
                money(rs.getBigDecimal("PRICE")),
                rs.getString("LEGACY_SALECLAS_CD"));
    }

    private static Long money(BigDecimal price) {
        return price == null ? null : price.longValue();
    }

    private static String sql(String name) {
        try {
            return new ClassPathResource("sql/regional/" + name).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("sql/regional/" + name, ex);
        }
    }
}
