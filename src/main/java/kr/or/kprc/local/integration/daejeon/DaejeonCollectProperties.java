package kr.or.kprc.local.integration.daejeon;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 대전충청 입찰·관광 수집 설정(kprc.daejeon.collect). */
@ConfigurationProperties(prefix = "kprc.daejeon.collect")
public class DaejeonCollectProperties {

    /** 스케줄·기동 시 수집 여부 */
    private boolean enabled = true;
    /** 비우거나 "-" 이면 스케줄 안 함. 입찰 주기는 kprc.collect.daejeon.cron 사용. */
    private String cron = "-";
    /** true면 앱 기동 시 대전 수집. */
    private boolean runOnStartup = false;
    /** 공공데이터포털 Decoding 인증키. 비어 있으면 수집 생략(기존 스냅샷만 사용). */
    private String serviceKey = "";
    /** HTTP 읽기 제한 시간. */
    private Duration timeout = Duration.ofSeconds(30);

    /** 나라장터 입찰 호출 설정. */
    private G2b g2b = new G2b();
    /** KorService2 관광 수집 설정. */
    private Tour tour = new Tour();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getCron() { return cron; }
    public void setCron(String cron) { this.cron = cron; }
    public boolean isRunOnStartup() { return runOnStartup; }
    public void setRunOnStartup(boolean runOnStartup) { this.runOnStartup = runOnStartup; }
    public String getServiceKey() { return serviceKey; }
    public void setServiceKey(String serviceKey) { this.serviceKey = serviceKey; }
    public Duration getTimeout() { return timeout; }
    public void setTimeout(Duration timeout) { this.timeout = timeout; }
    public G2b getG2b() { return g2b; }
    public void setG2b(G2b g2b) { this.g2b = g2b; }
    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { this.tour = tour; }

    /** 나라장터 입찰공고 서비스 호출 설정. */
    public static class G2b {
        /** 입찰 수집 사용 여부. */
        private boolean enabled = true;
        /** BidPublicInfoService02 기본 주소. */
        private String baseUrl = "https://apis.data.go.kr/1230000/ad/BidPublicInfoService02";
        /** 물품·공사·용역 오퍼레이션. */
        private List<String> operations = new ArrayList<>(List.of(
                "getBidPblancListInfoThng02",
                "getBidPblancListInfoCnstwk02",
                "getBidPblancListInfoServc02"));
        /** 조회 일수. API 1회 상한은 7일. */
        private int days = 7;
        /** 페이지당 행 수. */
        private int rows = 200;
        /** 오퍼레이션당 최대 페이지. */
        private int maxPages = 40;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public List<String> getOperations() { return operations; }
        public void setOperations(List<String> operations) { this.operations = operations; }
        public int getDays() { return days; }
        public void setDays(int days) { this.days = days; }
        public int getRows() { return rows; }
        public void setRows(int rows) { this.rows = rows; }
        public int getMaxPages() { return maxPages; }
        public void setMaxPages(int maxPages) { this.maxPages = maxPages; }
    }

    /** 한국관광공사 KorService2 호출 설정. */
    public static class Tour {
        /** 관광 수집 사용 여부. */
        private boolean enabled = true;
        /** 국문 관광정보(KorService2) 전용 키. 비우면 공통 service-key 사용. */
        private String serviceKey = "";
        /** KorService2 기본 주소. */
        private String baseUrl = "https://apis.data.go.kr/B551011/KorService2";
        /**
         * 장소 목록: KorService2 searchKeyword2 사용.
         * areaBasedList2는 대전 등 일부 areaCode에서 totalCount가 극히 적어 키워드 검색이 안정적이다.
         */
        private String listOperation = "searchKeyword2";
        /** 축제 목록 오퍼레이션. */
        private String festivalOperation = "searchFestival2";
        /** 지역·콘텐츠유형당 1페이지 행 수(공공누리 1유형 사진을 더 찾기 위해 넉넉히) */
        private int perType = 50;
        /** 키워드 검색 추가 페이지(1유형 사진이 부족할 때만) */
        private int maxPages = 3;
        /** 지역·콘텐츠유형당 목표 1유형 사진 건수(확보되면 다음 페이지 중단) */
        private int preferImageCount = 10;
        /** 축제 조회 행 수. */
        private int festivalRows = 40;
        /** 지역명 → TourAPI areaCode. */
        private Map<String, String> regionCodes = defaultRegions();

        private static Map<String, String> defaultRegions() {
            Map<String, String> map = new LinkedHashMap<>();
            map.put("대전", "3");
            map.put("세종", "8");
            map.put("충북", "33");
            map.put("충남", "34");
            return map;
        }

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getServiceKey() { return serviceKey; }
        public void setServiceKey(String serviceKey) { this.serviceKey = serviceKey; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getListOperation() { return listOperation; }
        public void setListOperation(String listOperation) { this.listOperation = listOperation; }
        public String getFestivalOperation() { return festivalOperation; }
        public void setFestivalOperation(String festivalOperation) { this.festivalOperation = festivalOperation; }
        public int getPerType() { return perType; }
        public void setPerType(int perType) { this.perType = perType; }
        public int getMaxPages() { return maxPages; }
        public void setMaxPages(int maxPages) { this.maxPages = maxPages; }
        public int getPreferImageCount() { return preferImageCount; }
        public void setPreferImageCount(int preferImageCount) { this.preferImageCount = preferImageCount; }
        public int getFestivalRows() { return festivalRows; }
        public void setFestivalRows(int festivalRows) { this.festivalRows = festivalRows; }
        public Map<String, String> getRegionCodes() { return regionCodes; }
        public void setRegionCodes(Map<String, String> regionCodes) { this.regionCodes = regionCodes; }
    }
}
