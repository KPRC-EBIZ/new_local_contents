package kr.or.kprc.local.integration.api;

/** 부산 협력기관 조회. */
public interface BusanPartnerClient {
    /** 협력기관 목록. 미구현이면 미연결. */
    ApiResult<Void> partners();
}
