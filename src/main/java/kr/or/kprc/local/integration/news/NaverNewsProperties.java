package kr.or.kprc.local.integration.news;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 네이버 뉴스 검색 설정(kprc.news.naver). */
@ConfigurationProperties(prefix = "kprc.news.naver")
public class NaverNewsProperties {

    /** 수집 사용 여부. */
    private boolean enabled;
    /** true면 기동 직후 한 번 수집. */
    private boolean runOnStartup = true;
    /** API Hub 기본 주소. */
    private String baseUrl = "https://naverapihub.apigw.ntruss.com";
    /** 뉴스 검색 경로. */
    private String newsPath = "/search/v1/news";
    /** NCP API Key ID. */
    private String clientId = "";
    /** NCP API Key. */
    private String clientSecret = "";
    /** HTTP 읽기 제한 시간. */
    private Duration timeout = Duration.ofSeconds(10);
    /** 검색어당 조회 건수. */
    private int display = 10;
    /** 정렬. date면 최신순. */
    private String sort = "date";
    /** 쉼표로 구분한 검색어. */
    private String queries = "부산 산업,울산 산업,경남 산업";
    /** 수집 크론(KST). 비우거나 "-"이면 스케줄 없음. */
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
