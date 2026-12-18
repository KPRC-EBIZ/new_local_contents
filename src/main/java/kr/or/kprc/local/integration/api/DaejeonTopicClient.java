package kr.or.kprc.local.integration.api;

import java.util.Map;

/** 대전충청 관광·축제 주제 조회. */
public interface DaejeonTopicClient {
    /** 장소·축제 묶음. 스냅샷이 없으면 미연결. */
    ApiResult<Map<String, Object>> topics();
}
