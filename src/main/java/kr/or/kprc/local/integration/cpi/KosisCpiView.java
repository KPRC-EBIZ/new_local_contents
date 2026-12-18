package kr.or.kprc.local.integration.cpi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 총지수 시계열로 화면용 전월비·전년동월비를 만든다. 비율은 API에 없다. */
public final class KosisCpiView {

    /** 지역코드·기간(yyyyMM)·총지수 한 점. */
    public record Point(String code, String period, String index) {
    }

    /** 화면 지역: 코드, 이름, 배지. 부산만 「우리 지역」. */
    private static final String[][] REGIONS = {
            {"T10", "전국", ""},
            {"T12", "부산", "우리 지역"},
            {"T17", "울산", ""},
            {"T90", "경남", ""}
    };

    private KosisCpiView() {
    }

    /** 최신 월 기준 지역별 지수·전월비·전년동월비와 부산 추이를 만든다. 부산 총지수가 없으면 null. */
    public static Map<String, Object> build(List<Point> points, String unit) {
        Map<String, String> index = new LinkedHashMap<>();
        String latest = "";
        for (Point point : points) {
            if (point.code() == null || point.period() == null || point.period().length() != 6) {
                continue;
            }
            if (point.index() == null || point.index().isBlank()) {
                continue;
            }
            index.put(point.code() + "|" + point.period(), point.index());
            if (point.period().compareTo(latest) > 0) {
                latest = point.period();
            }
        }
        if (latest.isEmpty() || index.get("T12|" + latest) == null) {
            return null;
        }
        String prev = shift(latest, -1);
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("period", latest);
        view.put("pill", latest.substring(0, 4) + "년 " + monthLabel(latest) + " · " + unitLabel(unit));
        view.put("prevLabel", monthLabel(prev));
        view.put("monthLabel", monthLabel(latest));
        List<Map<String, Object>> regions = new ArrayList<>();
        for (String[] region : REGIONS) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", region[1]);
            row.put("badge", region[2]);
            row.put("index", index.get(region[0] + "|" + latest));
            row.put("mom", pct(index.get(region[0] + "|" + latest), index.get(region[0] + "|" + prev)));
            row.put("yoy", pct(index.get(region[0] + "|" + latest), index.get(region[0] + "|" + shift(latest, -12))));
            row.put("prevYoy", pct(index.get(region[0] + "|" + prev), index.get(region[0] + "|" + shift(prev, -12))));
            regions.add(row);
        }
        view.put("regions", regions);
        view.put("headline", regions.get(1));
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int back = 3; back >= 0; back--) {
            String period = shift(latest, -back);
            Double yoy = pct(index.get("T12|" + period), index.get("T12|" + shift(period, -12)));
            if (yoy == null) {
                continue;
            }
            Map<String, Object> bar = new LinkedHashMap<>();
            bar.put("label", monthLabel(period));
            bar.put("yoy", yoy);
            bar.put("current", back == 0);
            trend.add(bar);
        }
        view.put("trend", trend);
        return view;
    }

    static String shift(String yyyyMm, int months) {
        int total = Integer.parseInt(yyyyMm.substring(0, 4)) * 12
                + Integer.parseInt(yyyyMm.substring(4, 6)) - 1 + months;
        int year = Math.floorDiv(total, 12);
        int month = Math.floorMod(total, 12) + 1;
        return String.format("%04d%02d", year, month);
    }

    static Double pct(String now, String base) {
        if (now == null || base == null) {
            return null;
        }
        try {
            BigDecimal current = new BigDecimal(now.trim());
            BigDecimal previous = new BigDecimal(base.trim());
            if (previous.signum() == 0) {
                return null;
            }
            return current.subtract(previous).multiply(BigDecimal.valueOf(100))
                    .divide(previous, 1, RoundingMode.HALF_UP)
                    .doubleValue();
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String monthLabel(String yyyyMm) {
        return Integer.parseInt(yyyyMm.substring(4, 6)) + "월";
    }

    private static String unitLabel(String unit) {
        if (unit == null || unit.isBlank()) {
            return "2020=100";
        }
        return unit.replace('＝', '=').replace(" ", "");
    }
}
