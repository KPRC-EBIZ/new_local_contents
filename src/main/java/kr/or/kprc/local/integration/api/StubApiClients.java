package kr.or.kprc.local.integration.api;

import org.springframework.stereotype.Component;

@Component
class StubMaterialNewsClient implements MaterialNewsClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubMaterialNewsClient(ApiClientProperties properties) { this.endpoint = properties.getMaterialNews(); }
    @Override public ApiResult<Void> relatedNews(String itemId) { return pending(); }
    private ApiResult<Void> pending() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

@Component
class StubBusanPlaceClient implements BusanPlaceClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubBusanPlaceClient(ApiClientProperties properties) { this.endpoint = properties.getBusanPlaces(); }
    @Override public ApiResult<Void> places() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

@Component
class StubBusanBidClient implements BusanBidClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubBusanBidClient(ApiClientProperties properties) { this.endpoint = properties.getBusanBids(); }
    @Override public ApiResult<java.util.List<kr.or.kprc.local.branch.dto.BranchNoticeRow>> bids() {
        return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected();
    }
}

@Component
class StubBusanPartnerClient implements BusanPartnerClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubBusanPartnerClient(ApiClientProperties properties) { this.endpoint = properties.getBusanPartners(); }
    @Override public ApiResult<Void> partners() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

@Component
class StubDaejeonNewsClient implements DaejeonNewsClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubDaejeonNewsClient(ApiClientProperties properties) { this.endpoint = properties.getDaejeonNews(); }
    @Override public ApiResult<Void> news() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

@Component
class StubDaejeonBidClient implements DaejeonBidClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubDaejeonBidClient(ApiClientProperties properties) { this.endpoint = properties.getDaejeonBids(); }
    @Override public ApiResult<java.util.List<kr.or.kprc.local.branch.dto.BranchNoticeRow>> bids() {
        return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected();
    }
}

@Component
class StubDaejeonTopicClient implements DaejeonTopicClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubDaejeonTopicClient(ApiClientProperties properties) { this.endpoint = properties.getDaejeonTopics(); }
    @Override public ApiResult<Void> topics() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

@Component
class StubDaeguBidClient implements DaeguBidClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubDaeguBidClient(ApiClientProperties properties) { this.endpoint = properties.getDaeguBids(); }
    @Override public ApiResult<Void> bids() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}

@Component
class StubGwangjuPlaceClient implements GwangjuPlaceClient {
    private final ApiClientProperties.Endpoint endpoint;
    StubGwangjuPlaceClient(ApiClientProperties properties) { this.endpoint = properties.getGwangjuPlaces(); }
    @Override public ApiResult<Void> places() { return endpoint == null ? ApiResult.notConnected() : ApiResult.notConnected(); }
}
