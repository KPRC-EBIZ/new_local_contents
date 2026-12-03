package kr.or.kprc.local.integration.api;

public record ApiResult<T>(ApiStatus status, T body) {

    public static <T> ApiResult<T> notConnected() {
        return new ApiResult<>(ApiStatus.NOT_CONNECTED, null);
    }
}
