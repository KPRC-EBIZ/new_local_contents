package kr.or.kprc.local.integration.api;

import java.util.Map;

public interface DaejeonTopicClient {
    ApiResult<Map<String, Object>> topics();
}
