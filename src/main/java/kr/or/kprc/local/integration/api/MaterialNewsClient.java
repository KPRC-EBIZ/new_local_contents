package kr.or.kprc.local.integration.api;

/** 자재 관련 뉴스 조회. */
public interface MaterialNewsClient {
    /** 자재 id에 연결된 뉴스. 미구현이면 미연결. */
    ApiResult<Void> relatedNews(String itemId);
}
