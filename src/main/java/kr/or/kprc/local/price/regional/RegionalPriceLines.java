package kr.or.kprc.local.price.regional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 한 품목은 가장 최근 월의 가장 높은 버전 한 줄이다. 지역은 열이고, 추이는 최근 36개월이다. */
public final class RegionalPriceLines {

    private static final int MONTHS = 36;

    private RegionalPriceLines() {
    }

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

    public record MonthPoint(int year, int month, Map<String, Long> prices) {
    }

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
            List<MonthPoint> trend,
            Map<String, String> steps) {
    }

    public static List<Line> pivot(List<Flat> flats) {
        Map<String, List<Flat>> byProduct = new LinkedHashMap<>();
        for (Flat flat : flats) {
            byProduct.computeIfAbsent(textKey(flat), key -> new ArrayList<>()).add(flat);
        }
        List<Line> lines = new ArrayList<>();
        for (List<Flat> group : byProduct.values()) {
            Map<Integer, Integer> versionByMonth = new HashMap<>();
            for (Flat flat : group) {
                versionByMonth.merge(flat.year() * 100 + flat.month(), flat.version(), Math::max);
            }
            int latestStamp = versionByMonth.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
            Map<Integer, Mutable> trend = new LinkedHashMap<>();
            for (Flat flat : group) {
                int stamp = flat.year() * 100 + flat.month();
                if (flat.version() != versionByMonth.get(stamp)) {
                    continue;
                }
                trend.computeIfAbsent(stamp, key -> new Mutable(flat)).put(flat);
            }
            Mutable row = trend.get(latestStamp);
            List<MonthPoint> points = fillMonths(latestStamp, trend);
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
                    List.copyOf(points),
                    row.namedSteps()));
        }
        lines.sort(Comparator.comparing((Line line) -> norm(line.itemName()))
                .thenComparing(line -> norm(line.vendorName()))
                .thenComparing(Line::spec, RegionalPriceLines::compareSpec));
        return List.copyOf(lines);
    }

    /** 최신 월부터 36칸. 없는 달은 빈 가격으로 두어 그래프 가로축을 맞춘다. */
    private static List<MonthPoint> fillMonths(int latestStamp, Map<Integer, Mutable> trend) {
        YearMonth end = YearMonth.of(latestStamp / 100, latestStamp % 100);
        YearMonth start = end.minusMonths(MONTHS - 1L);
        List<MonthPoint> points = new ArrayList<>(MONTHS);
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

    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");

    private static List<BigDecimal> numbers(String value) {
        List<BigDecimal> numbers = new ArrayList<>();
        Matcher matcher = NUMBER.matcher(value);
        while (matcher.find()) {
            numbers.add(new BigDecimal(matcher.group()));
        }
        return numbers;
    }

    private static String textKey(Flat flat) {
        return norm(flat.itemName()) + "\n" + norm(flat.vendorName()) + "\n" + norm(flat.modelName()) + "\n" + norm(flat.spec()) + "\n" + norm(flat.unit());
    }

    private static String norm(String value) {
        return value == null ? "" : value.trim();
    }

    static String circle(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        String trimmed = code.trim();
        if (trimmed.length() != 1 || trimmed.charAt(0) < '0' || trimmed.charAt(0) > '9') {
            return "";
        }
        return "⓪①②③④⑤⑥⑦⑧⑨".substring(trimmed.charAt(0) - '0', trimmed.charAt(0) - '0' + 1);
    }

    static String shownSpec(Flat flat) {
        if (flat.spec() != null && !flat.spec().isBlank()) {
            return flat.spec();
        }
        return flat.modelName() == null ? "" : flat.modelName();
    }

    private static final class Mutable {
        private final Flat flat;
        private final Map<String, Long> prices = new LinkedHashMap<>();
        private final Map<String, String> names = new LinkedHashMap<>();
        private final Map<String, String> steps = new LinkedHashMap<>();

        private Mutable(Flat flat) {
            this.flat = flat;
        }

        private void put(Flat row) {
            if (row.regionId() == null || row.regionId().isBlank()) {
                return;
            }
            prices.putIfAbsent(row.regionId(), row.price());
            if (row.regionName() != null && !row.regionName().isBlank()) {
                names.putIfAbsent(row.regionId(), row.regionName());
            }
            String mark = circle(row.saleClass());
            if (!mark.isEmpty()) {
                steps.putIfAbsent(row.regionId(), mark);
            }
        }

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

        private Map<String, String> namedSteps() {
            Map<String, String> named = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : steps.entrySet()) {
                String name = names.get(entry.getKey());
                if (name != null) {
                    named.putIfAbsent(name, entry.getValue());
                }
            }
            return named;
        }
    }
}
