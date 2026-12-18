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

/** 지회 화면이 읽는 연동 상태·입찰·통계 JSON을 만든다. */
@Component
public class BranchPendingFeed {

    /** 연동 전 자리표시 문구. */
    private static final String API_PENDING = "API 연동 전";
    private final ObjectMapper mapper;
    private final BranchStatProvider stats;
    private final PendingUrlCatalog urls;
    private final BusanBidClient busanBids;
    private final DaejeonNewsClient daejeonNews;
    private final DaejeonBidClient daejeonBids;
    private final DaejeonTopicClient daejeonTopics;
    private final DaeguBidClient daeguBids;

    /** 지회 API 클라이언트와 통계 제공자를 받는다. */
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

    /** 부산·대전·대구 연동 상태, 통계, 대기 URL 메시지를 JSON으로 만든다. */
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

    /** 부산 입찰. 실패하면 'API 연동 전' 자리표시 6건을 넣는다. */
    private Map<String, Object> busanBids() {
        ApiResult<List<BranchNoticeRow>> result = busanBids.bids();
        Map<String, Object> area = status(result);
        List<BranchNoticeRow> items = result.status() == ApiStatus.OK && result.body() != null
                ? result.body()
                : standInNotices(6);
        area.put("items", items);
        return area;
    }

    /** 대전 입찰. 성공이거나 빈 결과일 때만 목록과 건수를 넣는다. */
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

    /** 대전 토픽. 성공이면 본문을 상태 맵에 합친다. */
    private Map<String, Object> daejeonTopics() {
        ApiResult<Map<String, Object>> result = daejeonTopics.topics();
        Map<String, Object> area = status(result);
        if (result.status() == ApiStatus.OK && result.body() != null) {
            area.putAll(result.body());
        }
        return area;
    }

    /** 통계 계열을 key별 맵으로 만든다. */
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

    /** 연동 상태 이름과 연결 여부. */
    private static Map<String, Object> status(ApiResult<?> result) {
        Map<String, Object> area = new LinkedHashMap<>();
        area.put("status", result.status().name());
        area.put("connected", result.status() == ApiStatus.OK);
        return area;
    }

    /** 연동 전 자리표시 공고를 count건 만든다. */
    private static List<BranchNoticeRow> standInNotices(int count) {
        List<BranchNoticeRow> rows = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            rows.add(new BranchNoticeRow(API_PENDING, API_PENDING, API_PENDING, API_PENDING, 0, API_PENDING));
        }
        return rows;
    }
}
