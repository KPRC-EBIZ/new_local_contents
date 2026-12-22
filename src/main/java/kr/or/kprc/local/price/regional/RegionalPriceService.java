package kr.or.kprc.local.price.regional;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import kr.or.kprc.local.price.regional.RegionalPriceLines.Line;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** 지역별 가격 시트 조회와 TTL 캐시. kprc.price-db.enabled=true 일 때만 빈 등록. */
@Service
@ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
public class RegionalPriceService {

    private static final Logger log = LoggerFactory.getLogger(RegionalPriceService.class);
    // shortcut: TTL로만 갱신, 마감·정정 직후 무효화 배치를 붙일 때 교체
    /** 캐시 유지 시간 */
    private static final long TTL_MS = TimeUnit.HOURS.toMillis(6);
    /** 가격 행 캐시 상한 */
    private static final int MAX_ROW_ENTRIES = 48;
    /** 품종 목록 캐시 상한 */
    private static final int MAX_TYPE_ENTRIES = 32;

    private final RegionalPriceRepository prices;
    /** 대분류 id → 품종 옵션 */
    private final ConcurrentHashMap<String, Entry<List<RegionalPriceSheet.Option>>> typesByMain = new ConcurrentHashMap<>();
    /** 대분류·품종 → 가격 행 */
    private final ConcurrentHashMap<String, Entry<List<Line>>> rowsBySheet = new ConcurrentHashMap<>();
    /** 캐시 적재는 이 잠금 하나로 직렬화 */
    private final Object loadLock = new Object();
    /** 대분류 옵션. null이면 아직 안 읽음 */
    private volatile Entry<List<RegionalPriceSheet.Option>> categories;

    public RegionalPriceService(RegionalPriceRepository prices) {
        this.prices = prices;
    }

    /** 선택 대분류·품종의 시트. listsOnly면 가격 행은 비운다. */
    public RegionalPriceSheet sheet(String mainId, String typeId, boolean listsOnly) {
        List<RegionalPriceSheet.Option> mains = cachedCategories();
        RegionalPriceSheet.Option main = pick(mains, mainId, "공통자재");
        if (main == null) {
            return RegionalPriceSheet.empty();
        }
        List<RegionalPriceSheet.Option> types = cachedTypes(main.id());
        RegionalPriceSheet.Option type = pick(types, typeId, null);
        List<Line> rows = listsOnly || type == null
                ? List.of()
                : cachedRows(main.id(), type.id());
        return new RegionalPriceSheet(
                mains,
                main.id(),
                main.name(),
                types,
                type == null ? "" : type.id(),
                type == null ? "" : type.name(),
                rows);
    }

    /** 마감·정정 반영 직후 호출. */
    public void clearCache() {
        categories = null;
        typesByMain.clear();
        rowsBySheet.clear();
        prices.clearOptions();
    }

    /** 기동 직후 기본 시트를 미리 읽는다. 실패해도 기동은 계속된다. */
    @EventListener(ApplicationReadyEvent.class)
    void warmDefaultSheet() {
        try {
            sheet(null, null, false);
            log.info("지역별가격 기본 시트 캐시를 준비했습니다.");
        } catch (RuntimeException ex) {
            log.warn("지역별가격 기본 시트 캐시 준비에 실패했습니다.", ex);
        }
    }

    /** 대분류 목록. 유효한 캐시가 있으면 그대로, 없으면 DB. */
    private List<RegionalPriceSheet.Option> cachedCategories() {
        Entry<List<RegionalPriceSheet.Option>> hit = categories;
        if (hit != null && hit.live()) {
            return hit.value;
        }
        synchronized (loadLock) {
            hit = categories;
            if (hit != null && hit.live()) {
                return hit.value;
            }
            List<RegionalPriceSheet.Option> loaded = List.copyOf(prices.categories());
            categories = new Entry<>(loaded, System.currentTimeMillis() + TTL_MS);
            return loaded;
        }
    }

    /** 대분류의 품종 목록 캐시. */
    private List<RegionalPriceSheet.Option> cachedTypes(String mainId) {
        Entry<List<RegionalPriceSheet.Option>> hit = typesByMain.get(mainId);
        if (hit != null && hit.live()) {
            return hit.value;
        }
        synchronized (loadLock) {
            hit = typesByMain.get(mainId);
            if (hit != null && hit.live()) {
                return hit.value;
            }
            List<RegionalPriceSheet.Option> loaded = List.copyOf(prices.types(mainId));
            typesByMain.put(mainId, new Entry<>(loaded, System.currentTimeMillis() + TTL_MS));
            trim(typesByMain, MAX_TYPE_ENTRIES, mainId);
            return loaded;
        }
    }

    /** 대분류·품종 가격 행 캐시. 키는 두 id를 널 문자로 잇는다. */
    private List<Line> cachedRows(String mainId, String typeId) {
        String key = mainId + '\0' + typeId;
        Entry<List<Line>> hit = rowsBySheet.get(key);
        if (hit != null && hit.live()) {
            return hit.value;
        }
        synchronized (loadLock) {
            hit = rowsBySheet.get(key);
            if (hit != null && hit.live()) {
                return hit.value;
            }
            int latest = prices.latestMonth();
            List<Line> loaded = List.copyOf(RegionalPriceLines.pivot(prices.prices(mainId, typeId), latest));
            rowsBySheet.put(key, new Entry<>(loaded, System.currentTimeMillis() + TTL_MS));
            trim(rowsBySheet, MAX_ROW_ENTRIES, key);
            return loaded;
        }
    }

    /** 만료분을 지우고, 상한을 넘으면 방금 넣은 키만 남기고 앞부터 제거한다. */
    private static <T> void trim(ConcurrentHashMap<String, Entry<T>> map, int max, String keep) {
        if (map.size() <= max) {
            return;
        }
        map.entrySet().removeIf(entry -> !entry.getValue().live());
        if (map.size() <= max) {
            return;
        }
        Iterator<String> keys = map.keySet().iterator();
        while (map.size() > max && keys.hasNext()) {
            String next = keys.next();
            if (!next.equals(keep)) {
                keys.remove();
            }
        }
    }

    /** id가 있으면 id, 없으면 이름, 둘 다 없으면 첫 항목. */
    private static RegionalPriceSheet.Option pick(List<RegionalPriceSheet.Option> options, String id, String name) {
        if (id != null && !id.isBlank()) {
            for (RegionalPriceSheet.Option option : options) {
                if (id.equals(option.id())) {
                    return option;
                }
            }
        }
        if (name != null) {
            for (RegionalPriceSheet.Option option : options) {
                if (name.equals(option.name())) {
                    return option;
                }
            }
        }
        return options.isEmpty() ? null : options.get(0);
    }

    /** 만료 시각이 있는 캐시 값. */
    private record Entry<T>(T value, long expiresAt) {
        /** 아직 만료 전인지 */
        boolean live() {
            return System.currentTimeMillis() < expiresAt;
        }
    }
}
