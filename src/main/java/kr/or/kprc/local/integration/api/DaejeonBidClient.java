package kr.or.kprc.local.integration.api;

import java.util.List;
import kr.or.kprc.local.branch.dto.BranchNoticeRow;

/** 대전충청 입찰 공고 조회. */
public interface DaejeonBidClient {
    /** 공고 목록. 스냅샷이 없으면 미연결. */
    ApiResult<List<BranchNoticeRow>> bids();
}
