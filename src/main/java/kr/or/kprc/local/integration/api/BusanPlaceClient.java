package kr.or.kprc.local.integration.api;

/** 부산 장소 조회. */
public interface BusanPlaceClient {
    /** 장소 목록. 미구현이면 미연결. */
    ApiResult<Void> places();
}
