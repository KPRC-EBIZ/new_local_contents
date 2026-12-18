package kr.or.kprc.local.integration.daejeon;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kr.or.kprc.local.integration.api.ApiResult;
import kr.or.kprc.local.integration.api.DaejeonTopicClient;
import kr.or.kprc.local.integration.snapshot.SnapshotStore;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/** 대전 관광 스냅샷(daejeon/tour.json)을 주제 API 결과로 읽는다. */
@Component
@Primary
public class SnapshotDaejeonTopicClient implements DaejeonTopicClient {

    private final SnapshotStore snapshots;

    /** 관광 스냅샷을 읽을 저장소를 받는다. */
    public SnapshotDaejeonTopicClient(SnapshotStore snapshots) {
        this.snapshots = snapshots;
    }

    @Override
    /** 스냅샷의 장소·축제를 반환한다. 파일이 없으면 미연결. */
    public ApiResult<Map<String, Object>> topics() {
        return snapshots.read(DaejeonCollectService.TOUR_PATH)
                .map(this::toResult)
                .orElseGet(ApiResult::notConnected);
    }

    private ApiResult<Map<String, Object>> toResult(JsonNode root) {
        List<Map<String, Object>> places = readArray(root.path("places"));
        List<Map<String, Object>> festivals = readArray(root.path("festivals"));
        if (places.isEmpty() && festivals.isEmpty()) {
            return ApiResult.empty();
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("updatedAt", text(root, "updatedAt"));
        body.put("mode", text(root, "mode"));
        body.put("source", text(root, "source"));
        body.put("places", places);
        body.put("festivals", festivals);
        return ApiResult.ok(body);
    }

    private static List<Map<String, Object>> readArray(JsonNode arr) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (!arr.isArray()) {
            return list;
        }
        for (JsonNode x : arr) {
            Map<String, Object> row = new LinkedHashMap<>();
            x.properties().forEach(e -> row.put(e.getKey(), jsonValue(e.getValue())));
            list.add(row);
        }
        return list;
    }

    private static Object jsonValue(JsonNode n) {
        if (n == null || n.isNull() || n.isMissingNode()) {
            return null;
        }
        if (n.isNumber()) {
            return n.isIntegralNumber() ? n.asLong() : n.asDouble();
        }
        if (n.isBoolean()) {
            return n.asBoolean();
        }
        return n.asString();
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? "" : v.asString();
    }
}
