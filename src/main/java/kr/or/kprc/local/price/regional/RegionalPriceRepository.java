package kr.or.kprc.local.price.regional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Flat;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** 지역별 가격표 DB 조회. kprc.price-db.enabled=true 일 때만 빈 등록. */
@Repository
@ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
public class RegionalPriceRepository {

    /** 표시할 가격이 있는 대분류·품종 목록 — sql/regional/types.sql */
    private static final String TYPES = sql("types.sql");
    /** 신규 스냅샷 구간 가격 — sql/regional/prices-published.sql */
    private static final String PUBLISHED = sql("prices-published.sql");
    /** 레거시(KPAT) 구간 가격 — sql/regional/prices-legacy.sql */
    private static final String LEGACY = sql("prices-legacy.sql");
    /** 신규 마감의 최신 월. */
    private static final String LATEST_PUBLISHED =
            "SELECT MAX(SNAPSHOT_YEAR * 100 + SNAPSHOT_MONTH) FROM CLOSING_PRICE_PRESENTATION";
    /** 신규 마감이 없을 때만 구 발행의 최신 월. MAX 뒤에 숫자로 바꿔 행마다 변환하지 않는다. */
    private static final String LATEST_LEGACY = "SELECT TO_NUMBER(MAX(PRN_YM)) FROM KPAT_PRNSUMITEM";
    /** 지역별가격에서 빼는 대분류. 실제 목록 API에서 확인한 MAIN_ID. */
    private static final Set<String> HIDDEN_MAINS = Set.of("96", "97");
    private final JdbcTemplate jdbc;
    // 대분류와 품종 목록이 같은 조회를 두 번 실행하지 않도록 서비스 캐시와 같은 시간 동안 보관한다.
    private volatile List<OptionRow> optionCache;
    private volatile long optionCacheUntil;
    private volatile Integer latestMonthCache;
    private volatile long latestMonthUntil;

    public RegionalPriceRepository(@Qualifier("priceJdbcTemplate") JdbcTemplate priceJdbcTemplate) {
        this.jdbc = priceJdbcTemplate;
    }

    /** 대분류 드롭다운용 옵션. 표시할 품종이 없는 대분류는 빠진다. */
    public List<RegionalPriceSheet.Option> categories() {
        Map<String, RegionalPriceSheet.Option> mains = new java.util.LinkedHashMap<>();
        for (OptionRow row : options()) {
            mains.putIfAbsent(row.mainId(), new RegionalPriceSheet.Option(row.mainId(), row.mainName()));
        }
        return List.copyOf(mains.values());
    }

    /** 대분류에 속한 품종 드롭다운용 옵션 */
    public List<RegionalPriceSheet.Option> types(String mainId) {
        List<RegionalPriceSheet.Option> types = new ArrayList<>();
        for (OptionRow row : options()) {
            if (row.mainId().equals(mainId)) {
                types.add(new RegionalPriceSheet.Option(row.typeId(), row.typeName()));
            }
        }
        return types;
    }

    void clearOptions() {
        optionCache = null;
        latestMonthCache = null;
    }

    private synchronized List<OptionRow> options() {
        if (optionCache != null && System.currentTimeMillis() < optionCacheUntil) {
            return optionCache;
        }
        optionCache = List.copyOf(jdbc.query(
                TYPES,
                (rs, rowNum) -> new OptionRow(
                        rs.getString("MAIN_ID"),
                        rs.getString("MAIN_NAME"),
                        rs.getString("TYPE_ID"),
                        rs.getString("TYPE_NAME")),
                latestMonth()).stream().filter(row -> shownMain(row.mainId())).toList());
        optionCacheUntil = System.currentTimeMillis() + java.util.concurrent.TimeUnit.HOURS.toMillis(6);
        return optionCache;
    }

    int latestMonth() {
        Integer hit = latestMonthCache;
        if (hit != null && System.currentTimeMillis() < latestMonthUntil) {
            return hit;
        }
        synchronized (this) {
            hit = latestMonthCache;
            if (hit != null && System.currentTimeMillis() < latestMonthUntil) {
                return hit;
            }
            Integer latest = queryMonth(LATEST_PUBLISHED);
            if (latest == null) {
                latest = queryMonth(LATEST_LEGACY);
            }
            int month = latest == null ? 202610 : latest;
            latestMonthCache = month;
            latestMonthUntil = System.currentTimeMillis() + java.util.concurrent.TimeUnit.HOURS.toMillis(6);
            return month;
        }
    }

    private Integer queryMonth(String sql) {
        return jdbc.query(sql, rs -> rs.next() && rs.getObject(1) != null ? rs.getInt(1) : null);
    }

    /** 정부구매물자(물가자료하권)·기획조사는 목록과 품종에서 뺀다. */
    static boolean shownMain(String mainId) {
        return mainId != null && !HIDDEN_MAINS.contains(mainId.trim());
    }

    private record OptionRow(String mainId, String mainName, String typeId, String typeName) {
    }

    /**
     * 대분류·품종 기준 가격 행. 최신 스냅샷부터 {@link RegionalPricePeriod}로
     * published / legacy 구간을 나눠 각각 조회 후 합친다.
     */
    public List<Flat> prices(String mainId, String typeId) {
        RegionalPricePeriod period = RegionalPricePeriod.endingAt(latestMonth());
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
                    mainId,
                    typeId,
                    typeId,
                    typeId,
                    period.legacyFromYm(),
                    period.legacyToYm()));
        }
        return List.copyOf(RegionalPriceLines.onlyLatestItems(rows, latestMonth()));
    }

    /** ResultSet → 가격표 평탄 행 */
    private static Flat flat(ResultSet rs) throws SQLException {
        return new Flat(
                null,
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

    /** BigDecimal 단가 → Long (원 단위). null 유지 */
    private static Long money(BigDecimal price) {
        return price == null ? null : price.longValue();
    }

    /** classpath:sql/regional/{name} 파일을 문자열로 로드 */
    private static String sql(String name) {
        try {
            return new ClassPathResource("sql/regional/" + name).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("sql/regional/" + name, ex);
        }
    }
}
