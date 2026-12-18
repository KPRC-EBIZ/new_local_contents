package kr.or.kprc.local.integration.api;

/** 외부 API 호출 결과. 본문은 성공일 때만 있다. */
public record ApiResult<T>(ApiStatus status, T body) {

    /** 설정·연결이 없어 호출하지 않음. */
    public static <T> ApiResult<T> notConnected() {
        return new ApiResult<>(ApiStatus.NOT_CONNECTED, null);
    }

    /** 성공과 본문. */
    public static <T> ApiResult<T> ok(T body) {
        return new ApiResult<>(ApiStatus.OK, body);
    }

    /** 호출은 됐으나 데이터 없음. */
    public static <T> ApiResult<T> empty() {
        return new ApiResult<>(ApiStatus.EMPTY, null);
    }

    /** 조회 또는 파싱 실패. */
    public static <T> ApiResult<T> failed() {
        return new ApiResult<>(ApiStatus.FAILED, null);
    }
}
