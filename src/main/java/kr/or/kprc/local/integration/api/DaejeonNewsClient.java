package kr.or.kprc.local.integration.api;

/** 대전 뉴스 조회. */
public interface DaejeonNewsClient {
    /** 뉴스 목록. 미구현이면 미연결. */
    ApiResult<Void> news();
}
