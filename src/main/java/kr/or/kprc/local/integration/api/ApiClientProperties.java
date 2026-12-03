package kr.or.kprc.local.integration.api;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kprc.api")
public class ApiClientProperties {

    private Endpoint materialNews = new Endpoint();
    private Endpoint busanPlaces = new Endpoint();
    private Endpoint busanPartners = new Endpoint();
    private Endpoint busanBids = new Endpoint();
    private Endpoint daejeonNews = new Endpoint();
    private Endpoint daejeonBids = new Endpoint();
    private Endpoint daejeonTopics = new Endpoint();
    private Endpoint daeguBids = new Endpoint();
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

    public static class Endpoint {
        private String baseUrl = "";
        private String apiKey = "";
        private Duration timeout = Duration.ofSeconds(5);

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public Duration getTimeout() { return timeout; }
        public void setTimeout(Duration timeout) { this.timeout = timeout; }
    }
}
