package kr.or.kprc.local.integration.api;

public interface MaterialNewsClient {
    ApiResult<Void> relatedNews(String itemId);
}
