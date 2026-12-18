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

    /** 부산 입찰 화면은 스냅샷(busan/bids.json)을 읽는다. */
    @Component
    @Primary
    public static class Busan implements BusanBidClient {
        private final SnapshotStore snapshots;

        /** 부산 입찰 스냅샷을 읽을 저장소를 받는다. */
        public Busan(SnapshotStore snapshots) {
            this.snapshots = snapshots;
        }

        @Override
        /** 부산 입찰 스냅샷을 공고 목록으로 반환한다. 파일이 없으면 미연결. */
        public ApiResult<List<BranchNoticeRow>> bids() {
            return read(snapshots, "busan");
        }
    }

    /** 대구 입찰은 스냅샷 유무만 상태로 알려 준다. */
    @Component
    @Primary
    public static class Daegu implements DaeguBidClient {
        private final SnapshotStore snapshots;

        /** 대구 입찰 스냅샷을 읽을 저장소를 받는다. */
        public Daegu(SnapshotStore snapshots) {
            this.snapshots = snapshots;
        }

        @Override
        /** 스냅샷이 있으면 OK, 비었으면 EMPTY, 없으면 미연결. 본문은 비운다. */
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
