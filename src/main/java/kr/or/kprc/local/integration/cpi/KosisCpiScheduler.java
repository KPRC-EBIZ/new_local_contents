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

@Component
public class KosisCpiScheduler implements SchedulingConfigurer, ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(KosisCpiScheduler.class);
    private static final TimeZone KST = TimeZone.getTimeZone("Asia/Seoul");

    private final KosisCpiProperties properties;
    private final KosisCpiCollectService collectService;

    public KosisCpiScheduler(KosisCpiProperties properties, KosisCpiCollectService collectService) {
        this.properties = properties;
        this.collectService = collectService;
    }

    @Override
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
