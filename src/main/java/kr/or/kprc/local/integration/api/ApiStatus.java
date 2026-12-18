package kr.or.kprc.local.integration.api;

/** 외부 API 결과 상태. */
public enum ApiStatus {
    /** 엔드포인트 미설정 또는 스냅샷 없음. */
    NOT_CONNECTED,
    /** 데이터 있음. */
    OK,
    /** 응답은 왔으나 항목 없음. */
    EMPTY,
    /** 조회 또는 파싱 실패. */
    FAILED
}
