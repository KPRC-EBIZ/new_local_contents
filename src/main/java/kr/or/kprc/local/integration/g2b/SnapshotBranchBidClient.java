package kr.or.kprc.local.integration.g2b;

import java.util.ArrayList;
import java.util.List;
import kr.or.kprc.local.branch.dto.BranchNoticeRow;
import kr.or.kprc.local.integration.api.ApiResult;
import kr.or.kprc.local.integration.api.BusanBidClient;
import kr.or.kprc.local.integration.api.DaeguBidClient;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/** 부산·대구 입찰 pending 상태를 스냅샷 기준으로 OK 처리. */
public final class SnapshotBranchBidClient {

    private SnapshotBranchBidClient() {
    }

    static ApiResult<List<BranchNoticeRow>> read(SnapshotStore snapshots, String branchId) {
        return snapshots.read(BranchBidCollectService.bidsPath(branchId))
                .map(SnapshotBranchBidClient::toResult)
                .orElseGet(ApiResult::notConnected);
    }

    private static ApiResult<List<BranchNoticeRow>> toResult(JsonNode root) {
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

    @Component
    @Primary
    public static class Busan implements BusanBidClient {
        private final SnapshotStore snapshots;

        public Busan(SnapshotStore snapshots) {
            this.snapshots = snapshots;
        }

        @Override
        public ApiResult<List<BranchNoticeRow>> bids() {
            return read(snapshots, "busan");
        }
    }

    @Component
    @Primary
    public static class Daegu implements DaeguBidClient {
        private final SnapshotStore snapshots;

        public Daegu(SnapshotStore snapshots) {
            this.snapshots = snapshots;
        }

        @Override
        public ApiResult<Void> bids() {
            ApiResult<List<BranchNoticeRow>> r = read(snapshots, "daegu");
            return switch (r.status()) {
                case OK -> ApiResult.ok(null);
                case EMPTY -> ApiResult.empty();
                default -> ApiResult.notConnected();
            };
        }
    }
}
