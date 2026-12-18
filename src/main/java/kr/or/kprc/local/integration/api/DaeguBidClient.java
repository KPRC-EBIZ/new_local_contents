package kr.or.kprc.local.integration.api;

/** 대구 입찰 조회. 본문 없이 상태만 쓴다. */
public interface DaeguBidClient {
    /** 입찰 유무. 스냅샷이 없으면 미연결. */
    ApiResult<Void> bids();
}
