package kr.or.kprc.local.integration.daejeon;

import java.util.ArrayList;
import java.util.List;
import kr.or.kprc.local.branch.dto.BranchNoticeRow;
import kr.or.kprc.local.integration.api.ApiResult;
import kr.or.kprc.local.integration.api.DaejeonBidClient;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/** 대전 입찰 스냅샷(daejeon/bids.json)을 공고 목록으로 읽는다. */
@Component
@Primary
public class SnapshotDaejeonBidClient implements DaejeonBidClient {

    private final SnapshotStore snapshots;

    /** 입찰 스냅샷을 읽을 저장소를 받는다. */
    public SnapshotDaejeonBidClient(SnapshotStore snapshots) {
        this.snapshots = snapshots;
    }

    @Override
    /** 스냅샷 공고를 반환한다. 파일이 없으면 미연결. */
    public ApiResult<List<BranchNoticeRow>> bids() {
        return snapshots.read(DaejeonCollectService.BIDS_PATH)
                .map(this::toResult)
                .orElseGet(ApiResult::notConnected);
    }

    private ApiResult<List<BranchNoticeRow>> toResult(JsonNode root) {
        JsonNode items = root.path("items");
        if (!items.isArray() || items.isEmpty()) {
            return ApiResult.empty();
        }
        List<BranchNoticeRow> rows = new ArrayList<>();
        for (JsonNode x : items) {
            long amount = 0L;
            JsonNode priceWon = x.path("priceWon");
            if (priceWon.isNumber()) {
                amount = priceWon.asLong();
            }
            rows.add(new BranchNoticeRow(
                    text(x, "posted"),
                    text(x, "title"),
                    text(x, "agency"),
                    text(x, "kind"),
                    amount,
                    text(x, "status")));
        }
        return rows.isEmpty() ? ApiResult.empty() : ApiResult.ok(rows);
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? "" : v.asString();
    }
}
