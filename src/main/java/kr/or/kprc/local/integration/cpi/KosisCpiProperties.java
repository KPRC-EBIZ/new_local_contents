package kr.or.kprc.local.integration.cpi;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kprc.cpi.kosis")
public class KosisCpiProperties {

    private boolean enabled;
    private boolean runOnStartup;
    /** 비우면 기본 소비자물가 표 주소를 쓴다. 받은 전체 주소를 넣을 수 있다. */
    private String listUrl = "";
    private String apiKey = "";
    private Duration timeout = Duration.ofSeconds(20);
    /** 매월 3일 08:00, 실패하면 4일 08:00에 한 번 더. */
    private String cron = "0 0 8 3,4 * *";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isRunOnStartup() { return runOnStartup; }
    public void setRunOnStartup(boolean runOnStartup) { this.runOnStartup = runOnStartup; }
    public String getListUrl() { return listUrl; }
    public void setListUrl(String listUrl) { this.listUrl = listUrl; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public Duration getTimeout() { return timeout; }
    public void setTimeout(Duration timeout) { this.timeout = timeout; }
    public String getCron() { return cron; }
    public void setCron(String cron) { this.cron = cron; }
}
