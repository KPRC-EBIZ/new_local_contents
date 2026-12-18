package kr.or.kprc.local.integration.daejeon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 대전 수집을 기동 시와, 크론이 있으면 스케줄에 실행한다. */
@Component
@ConditionalOnProperty(prefix = "kprc.daejeon.collect", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DaejeonCollectScheduler implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DaejeonCollectScheduler.class);

    private final DaejeonCollectProperties properties;
    private final DaejeonCollectService collectService;

    /** 수집 설정과 수집 서비스를 받는다. */
    public DaejeonCollectScheduler(DaejeonCollectProperties properties, DaejeonCollectService collectService) {
        this.properties = properties;
        this.collectService = collectService;
    }

    @Override
    /** 기동 시 수집이 켜져 있으면 한 번 실행한다. */
    public void run(ApplicationArguments args) {
        if (!properties.isRunOnStartup()) {
            return;
        }
        try {
            collectService.collect();
        } catch (Exception ex) {
            log.warn("기동 시 대전 수집 실패", ex);
        }
    }

    /** 입찰 주기는 kprc.collect.daejeon.cron. 여기서는 Tour 등 대전 전용 수집용(기본 미지정). */
    @Scheduled(cron = "${kprc.daejeon.collect.cron:-}", zone = "Asia/Seoul")
    public void scheduled() {
        String cron = properties.getCron();
        if (cron == null || cron.isBlank() || "-".equals(cron.trim())) {
            return;
        }
        try {
            collectService.collect();
        } catch (Exception ex) {
            log.warn("스케줄 대전 수집 실패", ex);
        }
    }
}
