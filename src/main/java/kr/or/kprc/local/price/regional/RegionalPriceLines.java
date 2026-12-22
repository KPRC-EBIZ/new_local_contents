package kr.or.kprc.local.price.regional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 한 품목은 최신 월의 가장 높은 버전 한 줄이다. 최신 월에 표시 지역 가격이 없으면 줄을 만들지 않는다. */
public final class RegionalPriceLines {

    /** 추이 그래프 개월 수 */
    private static final int MONTHS = 36;
    /** 지역별 가격 목록에서 비교하는 지역. 최신 월에 이 지역 가격이 하나도 없으면 목록에서 뺀다. */
    private static final List<String> LISTED_REGIONS = List.of(
            "부산", "대전", "대구", "광주", "춘천", "강릉", "청주", "천안", "전주", "울산", "창원", "제주");

    private RegionalPriceLines() {
    }

    /** DB 한 행. 지역·월·버전이 펼쳐진 가격. saleClass는 등급 숫자. */
    public record Flat(
            String snapshotId,
            int year,
            int month,
            int version,
            String prodId,
            String saleCondId,
            String itemName,
            String vendorName,
            String modelName,
            String spec,
            String unit,
            String pageNo,
            String regionId,
            String regionName,
            Long price,
            String saleClass) {
    }

    /** 한 달의 지역명별 가격. 자료가 없는 달은 빈 맵. */
    public record MonthPoint(int year, int month, Map<String, Long> prices) {
    }

    /** 화면 한 줄. prices·latest는 최신 월 가격, trend는 36개월. */
    public record Line(
            String itemName,
            String vendorName,
            String spec,
            String unit,
            String pageNo,
            int year,
            int month,
            int version,
            String prodId,
            String saleCondId,
            Map<String, Long> prices,
            Map<String, Long> latest,
            List<MonthPoint> trend) {
    }

    /** 품목별로 모아 월마다 최고 버전만 남기고 한 줄로 만든다. */
    public static List<Line> pivot(List<Flat> flats) {
        int end = flats.stream().filter(RegionalPriceLines::listed).mapToInt(flat -> flat.year() * 100 + flat.month()).max().orElse(0);
        return pivot(flats, end);
    }

    /** trendEnd는 신규DB 최신 월이다. 표 가격도 그 월만 쓴다. */
    public static List<Line> pivot(List<Flat> flats, int trendEnd) {
        Map<String, List<Flat>> byProduct = new LinkedHashMap<>();
        for (Flat flat : onlyLatestItems(flats, trendEnd)) {
            byProduct.computeIfAbsent(textKey(flat), key -> new ArrayList<>()).add(flat);
        }
        List<Line> lines = new ArrayList<>();
        for (List<Flat> group : byProduct.values()) {
            Map<Integer, Integer> versionByMonth = new HashMap<>();
            for (Flat flat : group) {
                versionByMonth.merge(flat.year() * 100 + flat.month(), flat.version(), Math::max);
            }
            Map<Integer, Mutable> trend = new LinkedHashMap<>();
            for (Flat flat : group) {
                int stamp = flat.year() * 100 + flat.month();
                if (flat.version() != versionByMonth.get(stamp)) {
                    continue;
                }
                trend.computeIfAbsent(stamp, key -> new Mutable(flat)).put(flat);
            }
            Mutable row = trend.get(trendEnd);
            if (row == null || !hasListedPrice(row.namedPrices())) {
                continue;
            }
            List<MonthPoint> points = fillMonths(trendEnd, trend);
            Map<String, Long> prices = row.namedPrices();
            lines.add(new Line(
                    row.flat.itemName(),
                    row.flat.vendorName(),
                    shownSpec(row.flat),
                    row.flat.unit(),
                    row.flat.pageNo(),
                    row.flat.year(),
                    row.flat.month(),
                    row.flat.version(),
                    row.flat.prodId(),
                    row.flat.saleCondId(),
                    prices,
                    prices,
                    List.copyOf(points)));
        }
        lines.sort(Comparator.comparing((Line line) -> norm(line.itemName()))
                .thenComparing(line -> norm(line.vendorName()))
                .thenComparing(Line::spec, RegionalPriceLines::compareSpec));
        return List.copyOf(lines);
    }

    /** 최신 월에 표시 지역 가격이 있는 품목의 행만 남긴다. */
    static List<Flat> onlyLatestItems(List<Flat> flats, int latest) {
        Set<String> keys = new HashSet<>();
        for (Flat flat : flats) {
            if (listed(flat) && flat.price() != null && stamp(flat) == latest) {
                keys.add(textKey(flat));
            }
        }
        List<Flat> kept = new ArrayList<>();
        for (Flat flat : flats) {
            if (listed(flat) && keys.contains(textKey(flat))) {
                kept.add(flat);
            }
        }
        return kept;
    }

    /** 조회 상한 36개월 안에서, 표시 지역 가격이 처음 있는 달부터 최신 월까지 채운다. 중간 공백은 빈 달로 남긴다. */
    private static List<MonthPoint> fillMonths(int latestStamp, Map<Integer, Mutable> trend) {
        YearMonth end = YearMonth.of(latestStamp / 100, latestStamp % 100);
        YearMonth start = end.minusMonths(MONTHS - 1L);
        for (YearMonth month = start; !month.isAfter(end); month = month.plusMonths(1)) {
            Mutable values = trend.get(month.getYear() * 100 + month.getMonthValue());
            if (values != null && hasListedPrice(values.namedPrices())) {
                start = month;
                break;
            }
        }
        List<MonthPoint> points = new ArrayList<>();
        for (YearMonth month = start; !month.isAfter(end); month = month.plusMonths(1)) {
            int stamp = month.getYear() * 100 + month.getMonthValue();
            Mutable values = trend.get(stamp);
            points.add(new MonthPoint(
                    month.getYear(),
                    month.getMonthValue(),
                    values == null ? Map.of() : values.namedPrices()));
        }
        return points;
    }

    /** 규격에 나온 수를 앞에서부터 크기순으로 비교하고, 수가 같으면 원래 문구로 비교한다. */
    static int compareSpec(String left, String right) {
        String a = norm(left);
        String b = norm(right);
        List<BigDecimal> an = numbers(a);
        List<BigDecimal> bn = numbers(b);
        int n = Math.min(an.size(), bn.size());
        for (int i = 0; i < n; i++) {
            int compared = an.get(i).compareTo(bn.get(i));
            if (compared != 0) {
                return compared;
            }
        }
        int length = Integer.compare(an.size(), bn.size());
        return length != 0 ? length : a.compareTo(b);
    }

    /** 규격 문자열 안의 정수·소수 */
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");

    /** 규격에서 크기 비교에 쓸 숫자를 앞에서부터 뽑는다. */
    private static List<BigDecimal> numbers(String value) {
        List<BigDecimal> numbers = new ArrayList<>();
        Matcher matcher = NUMBER.matcher(value);
        while (matcher.find()) {
            numbers.add(new BigDecimal(matcher.group()));
        }
        return numbers;
    }

    /** 표시 대상 12개 지역만 표와 그래프에 넣는다. */
    private static boolean listed(Flat flat) {
        return flat.regionName() != null && LISTED_REGIONS.contains(flat.regionName().trim());
    }

    private static int stamp(Flat flat) {
        return flat.year() * 100 + flat.month();
    }

    private static boolean hasListedPrice(Map<String, Long> prices) {
        return LISTED_REGIONS.stream().anyMatch(region -> prices.get(region) != null);
    }

    /** 같은 화면 줄로 묶는 키. 품목·업체·모델·규격·단위. */
    private static String textKey(Flat flat) {
        return norm(flat.itemName()) + "\n" + norm(flat.vendorName()) + "\n" + norm(flat.modelName()) + "\n" + norm(flat.spec()) + "\n" + norm(flat.unit());
    }

    /** null은 빈 문자열, 아니면 앞뒤 공백 제거. */
    private static String norm(String value) {
        return value == null ? "" : value.trim();
    }

    /** 규격이 비어 있으면 모델명을 보여 준다. */
    static String shownSpec(Flat flat) {
        if (flat.spec() != null && !flat.spec().isBlank()) {
            return flat.spec();
        }
        return flat.modelName() == null ? "" : flat.modelName();
    }

    /** 같은 월의 지역 칸을 모으는 작업용 행. */
    private static final class Mutable {
        private final Flat flat;
        private final Map<String, Long> prices = new LinkedHashMap<>();
        private final Map<String, String> names = new LinkedHashMap<>();

        private Mutable(Flat flat) {
            this.flat = flat;
        }

        /** 지역 id별 가격·이름을 한 번씩만 넣는다. */
        private void put(Flat row) {
            if (row.regionId() == null || row.regionId().isBlank()) {
                return;
            }
            prices.putIfAbsent(row.regionId(), row.price());
            if (row.regionName() != null && !row.regionName().isBlank()) {
                names.putIfAbsent(row.regionId(), row.regionName());
            }
        }

        /** 지역 id 키를 지역명 키의 가격으로 바꾼다. */
        private Map<String, Long> namedPrices() {
            Map<String, Long> named = new LinkedHashMap<>();
            for (Map.Entry<String, Long> entry : prices.entrySet()) {
                String name = names.get(entry.getKey());
                if (name != null) {
                    named.putIfAbsent(name, entry.getValue());
                }
            }
            return named;
        }
    }
}
