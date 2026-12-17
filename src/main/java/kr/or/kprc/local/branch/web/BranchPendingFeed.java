package kr.or.kprc.local.branch.web;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kr.or.kprc.local.branch.dto.BranchNoticeRow;
import kr.or.kprc.local.branch.dto.BranchStatSeries;
import kr.or.kprc.local.branch.provider.BranchStatProvider;
import kr.or.kprc.local.integration.api.ApiResult;
import kr.or.kprc.local.integration.api.ApiStatus;
import kr.or.kprc.local.integration.api.BusanBidClient;
import kr.or.kprc.local.integration.api.DaeguBidClient;
import kr.or.kprc.local.integration.api.DaejeonBidClient;
import kr.or.kprc.local.integration.api.DaejeonNewsClient;
import kr.or.kprc.local.integration.api.DaejeonTopicClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class BranchPendingFeed {

    private static final String API_PENDING = "API 연동 전";
    private final ObjectMapper mapper;
    private final BranchStatProvider stats;
    private final PendingUrlCatalog urls;
    private final BusanBidClient busanBids;
    private final DaejeonNewsClient daejeonNews;
    private final DaejeonBidClient daejeonBids;
    private final DaejeonTopicClient daejeonTopics;
    private final DaeguBidClient daeguBids;

    public BranchPendingFeed(ObjectMapper mapper, BranchStatProvider stats, PendingUrlCatalog urls,
            BusanBidClient busanBids, DaejeonNewsClient daejeonNews, DaejeonBidClient daejeonBids,
            DaejeonTopicClient daejeonTopics, DaeguBidClient daeguBids) {
        this.mapper = mapper;
        this.stats = stats;
        this.urls = urls;
        this.busanBids = busanBids;
        this.daejeonNews = daejeonNews;
        this.daejeonBids = daejeonBids;
        this.daejeonTopics = daejeonTopics;
        this.daeguBids = daeguBids;
    }

    public String json() {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("busanBids", busanBids());
        root.put("daejeonNews", status(daejeonNews.news()));
        root.put("daejeonBids", daejeonBids());
        root.put("daejeonTopics", daejeonTopics());
        root.put("daeguBids", status(daeguBids.bids()));
        root.put("stats", statMap());
        Map<String, String> messages = new LinkedHashMap<>();
        for (PendingUrlCatalog.PendingUrl link : urls.links()) {
            messages.put(link.key(), link.message());
        }
        root.put("messages", messages);
        return mapper.writeValueAsString(root).replace("<", "\\u003c");
    }

    private Map<String, Object> busanBids() {
        ApiResult<List<BranchNoticeRow>> result = busanBids.bids();
        Map<String, Object> area = status(result);
        List<BranchNoticeRow> items = result.status() == ApiStatus.OK && result.body() != null
                ? result.body()
                : standInNotices(6);
        area.put("items", items);
        return area;
    }

    private Map<String, Object> daejeonBids() {
        ApiResult<List<BranchNoticeRow>> result = daejeonBids.bids();
        Map<String, Object> area = status(result);
        if (result.status() == ApiStatus.OK && result.body() != null) {
            area.put("items", result.body());
            area.put("count", result.body().size());
        } else if (result.status() == ApiStatus.EMPTY) {
            area.put("items", List.of());
            area.put("count", 0);
        }
        return area;
    }

    private Map<String, Object> daejeonTopics() {
        ApiResult<Map<String, Object>> result = daejeonTopics.topics();
        Map<String, Object> area = status(result);
        if (result.status() == ApiStatus.OK && result.body() != null) {
            area.putAll(result.body());
        }
        return area;
    }

    private Map<String, Object> statMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (BranchStatSeries series : stats.series()) {
            Map<String, Object> area = new LinkedHashMap<>();
            area.put("status", series.status());
            area.put("branchId", series.branchId());
            area.put("points", series.points());
            map.put(series.key(), area);
        }
        return map;
    }

    private static Map<String, Object> status(ApiResult<?> result) {
        Map<String, Object> area = new LinkedHashMap<>();
        area.put("status", result.status().name());
        area.put("connected", result.status() == ApiStatus.OK);
        return area;
    }

    private static List<BranchNoticeRow> standInNotices(int count) {
        List<BranchNoticeRow> rows = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            rows.add(new BranchNoticeRow(API_PENDING, API_PENDING, API_PENDING, API_PENDING, 0, API_PENDING));
        }
        return rows;
    }
}
