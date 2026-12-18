package kr.or.kprc.local.integration.api;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 지회 외부 API 엔드포인트 설정(kprc.api). 스텁이 참조한다. */
@ConfigurationProperties(prefix = "kprc.api")
public class ApiClientProperties {

    /** 자재 관련 뉴스. */
    private Endpoint materialNews = new Endpoint();
    /** 부산 장소. */
    private Endpoint busanPlaces = new Endpoint();
    /** 부산 협력기관. */
    private Endpoint busanPartners = new Endpoint();
    /** 부산 입찰. */
    private Endpoint busanBids = new Endpoint();
    /** 대전 뉴스. */
    private Endpoint daejeonNews = new Endpoint();
    /** 대전 입찰. */
    private Endpoint daejeonBids = new Endpoint();
    /** 대전 관광·축제. */
    private Endpoint daejeonTopics = new Endpoint();
    /** 대구 입찰. */
    private Endpoint daeguBids = new Endpoint();
    /** 광주 장소. */
    private Endpoint gwangjuPlaces = new Endpoint();

    public Endpoint getMaterialNews() { return materialNews; }
    public void setMaterialNews(Endpoint materialNews) { this.materialNews = materialNews; }
    public Endpoint getBusanPlaces() { return busanPlaces; }
    public void setBusanPlaces(Endpoint busanPlaces) { this.busanPlaces = busanPlaces; }
    public Endpoint getBusanPartners() { return busanPartners; }
    public void setBusanPartners(Endpoint busanPartners) { this.busanPartners = busanPartners; }
    public Endpoint getBusanBids() { return busanBids; }
    public void setBusanBids(Endpoint busanBids) { this.busanBids = busanBids; }
    public Endpoint getDaejeonNews() { return daejeonNews; }
    public void setDaejeonNews(Endpoint daejeonNews) { this.daejeonNews = daejeonNews; }
    public Endpoint getDaejeonBids() { return daejeonBids; }
    public void setDaejeonBids(Endpoint daejeonBids) { this.daejeonBids = daejeonBids; }
    public Endpoint getDaejeonTopics() { return daejeonTopics; }
    public void setDaejeonTopics(Endpoint daejeonTopics) { this.daejeonTopics = daejeonTopics; }
    public Endpoint getDaeguBids() { return daeguBids; }
    public void setDaeguBids(Endpoint daeguBids) { this.daeguBids = daeguBids; }
    public Endpoint getGwangjuPlaces() { return gwangjuPlaces; }
    public void setGwangjuPlaces(Endpoint gwangjuPlaces) { this.gwangjuPlaces = gwangjuPlaces; }

    /** 한 API의 주소·키·제한 시간. */
    public static class Endpoint {
        /** 기본 주소. 비면 미연결로 둔다. */
        private String baseUrl = "";
        /** 호출 인증키. */
        private String apiKey = "";
        /** HTTP 읽기 제한 시간. */
        private Duration timeout = Duration.ofSeconds(5);

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public Duration getTimeout() { return timeout; }
        public void setTimeout(Duration timeout) { this.timeout = timeout; }
    }
}
