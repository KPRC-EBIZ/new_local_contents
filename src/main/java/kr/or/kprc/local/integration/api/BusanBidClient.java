package kr.or.kprc.local.integration.api;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchNoticeRow;

public interface BusanBidClient {
    ApiResult<List<BranchNoticeRow>> bids();
}
