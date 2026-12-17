package kr.or.kprc.local.integration.news;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kprc.news.naver")
public class NaverNewsProperties {

    private boolean enabled;
    private boolean runOnStartup = true;
    private String baseUrl = "https://naverapihub.apigw.ntruss.com";
    private String newsPath = "/search/v1/news";
    private String clientId = "";
    private String clientSecret = "";
    private Duration timeout = Duration.ofSeconds(10);
    private int display = 10;
    private String sort = "date";
    private String queries = "부산 산업,울산 산업,경남 산업";
    private String cron = "0 0 7,15 * * *";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isRunOnStartup() { return runOnStartup; }
    public void setRunOnStartup(boolean runOnStartup) { this.runOnStartup = runOnStartup; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getNewsPath() { return newsPath; }
    public void setNewsPath(String newsPath) { this.newsPath = newsPath; }
    public String getClientId() { return clientId; }
    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    public String getClientSecret() { return clientSecret; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public Duration getTimeout() { return timeout; }
    public void setTimeout(Duration timeout) { this.timeout = timeout; }
    public int getDisplay() { return display; }
    public void setDisplay(int display) { this.display = display; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public String getQueries() { return queries; }
    public void setQueries(String queries) { this.queries = queries; }
    public String getCron() { return cron; }
    public void setCron(String cron) { this.cron = cron; }
}
