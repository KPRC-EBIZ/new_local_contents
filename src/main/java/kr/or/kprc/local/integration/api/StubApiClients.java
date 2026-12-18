package kr.or.kprc.local.integration.api;

import org.springframework.stereotype.Component;

/** 자재 관련 뉴스 API 스텁. 아직 외부 호출 없이 미연결을 반환한다. */
@Component
class StubMaterialNewsClient implements MaterialNewsClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubMaterialNewsClient(ApiClientProperties properties) { this.endpoint = properties.getMaterialNews(); }
    /** 자재 관련 뉴스. 엔드포인트 유무와 관계없이 미연결. */
    @Override public ApiResult<Void> relatedNews(String itemId) { return pending(); }
    private ApiResult<Void> pending() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

/** 부산 장소 API 스텁. 항상 미연결. */
@Component
class StubBusanPlaceClient implements BusanPlaceClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubBusanPlaceClient(ApiClientProperties properties) { this.endpoint = properties.getBusanPlaces(); }
    /** 부산 장소 목록. 아직 외부 API를 호출하지 않는다. */
    @Override public ApiResult<Void> places() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

/** 부산 입찰 API 스텁. 스냅샷 구현이 있으면 그쪽이 우선한다. */
@Component
class StubBusanBidClient implements BusanBidClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubBusanBidClient(ApiClientProperties properties) { this.endpoint = properties.getBusanBids(); }
    /** 부산 입찰. 아직 외부 API를 호출하지 않는다. */
    @Override public ApiResult<java.util.List<kr.or.kprc.local.branch.dto.BranchNoticeRow>> bids() {
        return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected();
    }
}

/** 부산 협력기관 API 스텁. 항상 미연결. */
@Component
class StubBusanPartnerClient implements BusanPartnerClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubBusanPartnerClient(ApiClientProperties properties) { this.endpoint = properties.getBusanPartners(); }
    /** 부산 협력기관 목록. 아직 외부 API를 호출하지 않는다. */
    @Override public ApiResult<Void> partners() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

/** 대전 뉴스 API 스텁. 항상 미연결. */
@Component
class StubDaejeonNewsClient implements DaejeonNewsClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubDaejeonNewsClient(ApiClientProperties properties) { this.endpoint = properties.getDaejeonNews(); }
    /** 대전 뉴스. 아직 외부 API를 호출하지 않는다. */
    @Override public ApiResult<Void> news() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

/** 대구 입찰 API 스텁. 스냅샷 구현이 있으면 그쪽이 우선한다. */
@Component
class StubDaeguBidClient implements DaeguBidClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubDaeguBidClient(ApiClientProperties properties) { this.endpoint = properties.getDaeguBids(); }
    /** 대구 입찰. 아직 외부 API를 호출하지 않는다. */
    @Override public ApiResult<Void> bids() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

/** 광주 장소 API 스텁. 항상 미연결. */
@Component
class StubGwangjuPlaceClient implements GwangjuPlaceClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubGwangjuPlaceClient(ApiClientProperties properties) { this.endpoint = properties.getGwangjuPlaces(); }
    /** 광주 장소 목록. 아직 외부 API를 호출하지 않는다. */
    @Override public ApiResult<Void> places() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}
