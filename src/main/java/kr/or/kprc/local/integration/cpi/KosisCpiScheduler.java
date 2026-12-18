package kr.or.kprc.local.integration.cpi;

import java.util.TimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** KOSIS 물가 수집을 크론과 기동 시점에 실행한다. */
@Component
public class KosisCpiScheduler implements SchedulingConfigurer, ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(KosisCpiScheduler.class);
    private static final TimeZone KST = TimeZone.getTimeZone("Asia/Seoul");

    private final KosisCpiProperties properties;
    private final KosisCpiCollectService collectService;

    /** 수집 설정과 수집 서비스를 받는다. */
    public KosisCpiScheduler(KosisCpiProperties properties, KosisCpiCollectService collectService) {
        this.properties = properties;
        this.collectService = collectService;
    }

    @Override
    /** 설정된 크론(KST)으로 수집을 등록한다. 비활성·미지정이면 등록하지 않는다. */
    public void configureTasks(ScheduledTaskRegistrar registrar) {
        if (!properties.isEnabled()) {
            return;
        }
        String cron = properties.getCron() == null ? "" : properties.getCron().trim();
        if (!StringUtils.hasText(cron) || "-".equals(cron)) {
            log.info("KOSIS 스케줄 미지정");
            return;
        }
        registrar.addCronTask(new CronTask(this::safeCollect, new CronTrigger(cron, KST.toZoneId())));
        log.info("KOSIS 소비자물가 스케줄 등록: {}", cron);
    }

    @Override
    /** 기동 시 수집이 켜져 있으면 한 번 실행한다. */
    public void run(ApplicationArguments args) {
        if (!properties.isEnabled() || !properties.isRunOnStartup()) {
            return;
        }
        safeCollect();
    }

    private void safeCollect() {
        try {
            collectService.collect();
        } catch (Exception ex) {
            log.warn("KOSIS 소비자물가 수집 실패", ex);
        }
    }
}
