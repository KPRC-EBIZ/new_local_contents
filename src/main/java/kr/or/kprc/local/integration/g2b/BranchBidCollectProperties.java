package kr.or.kprc.local.integration.g2b;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 지회별 나라장터 입찰 수집 설정.
 *
 * <p>갱신 주기(cron): Spring cron 6자리(초 분 시 일 월 요일), 시간대 Asia/Seoul.
 * 요구사항 1일 2회(06:30·13:30). 지회별 수분 간격(대전 30 / 부산 35 / 대구 40 / 광주 45분).
 * 미지정(스케줄 안 함) → 값을 비우거나 {@code -}
 */
@ConfigurationProperties(prefix = "kprc.collect")
public class BranchBidCollectProperties {

    /** 공통 인증키. 지회 service-key가 비면 이 값(또는 DATA_GO_KR_KEY) 사용. */
    private String sharedServiceKey = "";
    private Duration timeout = Duration.ofSeconds(30);
    private G2b g2b = new G2b();
    private Map<String, Branch> branches = defaultBranches();

    private static Map<String, Branch> defaultBranches() {
        Map<String, Branch> map = new LinkedHashMap<>();
        for (String id : List.of("daejeon", "busan", "daegu", "gwangju")) {
            map.put(id, new Branch());
        }
        return map;
    }

    public String getSharedServiceKey() {
        return sharedServiceKey;
    }

    public void setSharedServiceKey(String sharedServiceKey) {
        this.sharedServiceKey = sharedServiceKey;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public G2b getG2b() {
        return g2b;
    }

    public void setG2b(G2b g2b) {
        this.g2b = g2b;
    }

    public Map<String, Branch> getBranches() {
        return branches;
    }

    public void setBranches(Map<String, Branch> branches) {
        this.branches = branches;
    }

    public static class G2b {
        private String baseUrl = "https://apis.data.go.kr/1230000/ad/BidPublicInfoService02";
        private List<String> operations = new ArrayList<>(List.of(
                "getBidPblancListInfoThng02",
                "getBidPblancListInfoCnstwk02",
                "getBidPblancListInfoServc02"));
        private int days = 7;
        private int rows = 200;
        private int maxPages = 40;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public List<String> getOperations() {
            return operations;
        }

        public void setOperations(List<String> operations) {
            this.operations = operations;
        }

        public int getDays() {
            return days;
        }

        public void setDays(int days) {
            this.days = days;
        }

        public int getRows() {
            return rows;
        }

        public void setRows(int rows) {
            this.rows = rows;
        }

        public int getMaxPages() {
            return maxPages;
        }

        public void setMaxPages(int maxPages) {
            this.maxPages = maxPages;
        }
    }

    public static class Branch {
        private boolean enabled = true;
        /** 비어 있거나 "-" 이면 스케줄 등록 안 함. */
        private String cron = "-";
        private String serviceKey = "";
        /** true면 앱 기동 시 해당 지회만 입찰 수집. */
        private boolean runOnStartup = false;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getCron() {
            return cron;
        }

        public void setCron(String cron) {
            this.cron = cron;
        }

        public String getServiceKey() {
            return serviceKey;
        }

        public void setServiceKey(String serviceKey) {
            this.serviceKey = serviceKey;
        }

        public boolean isRunOnStartup() {
            return runOnStartup;
        }

        public void setRunOnStartup(boolean runOnStartup) {
            this.runOnStartup = runOnStartup;
        }
    }
}
