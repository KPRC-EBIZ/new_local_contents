package kr.or.kprc.local.integration.api;

public record ApiResult<T>(ApiStatus status, T body) {

    public static <T> ApiResult<T> notConnected() {
        return new ApiResult<>(ApiStatus.NOT_CONNECTED, null);
    }

    public static <T> ApiResult<T> ok(T body) {
        return new ApiResult<>(ApiStatus.OK, body);
    }

    public static <T> ApiResult<T> empty() {
        return new ApiResult<>(ApiStatus.EMPTY, null);
    }

    public static <T> ApiResult<T> failed() {
        return new ApiResult<>(ApiStatus.FAILED, null);
    }
}
