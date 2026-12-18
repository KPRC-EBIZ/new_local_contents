package kr.or.kprc.local.integration.g2b;

import java.util.Map;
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

/** 지회별 입찰 수집 크론을 등록하고, 설정된 지회는 기동 시 한 번 수집한다. */
@Component
public class BranchBidScheduler implements SchedulingConfigurer, ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BranchBidScheduler.class);
    private static final TimeZone KST = TimeZone.getTimeZone("Asia/Seoul");

    private final BranchBidCollectProperties properties;
    private final BranchBidCollectService collectService;

    /** 지회 수집 설정과 수집 서비스를 받는다. */
    public BranchBidScheduler(BranchBidCollectProperties properties, BranchBidCollectService collectService) {
        this.properties = properties;
        this.collectService = collectService;
    }

    @Override
    /** 지회 cron이 있으면 KST 기준으로 수집 작업을 등록한다. */
    public void configureTasks(ScheduledTaskRegistrar registrar) {
        for (Map.Entry<String, BranchBidCollectProperties.Branch> e : properties.getBranches().entrySet()) {
            String id = e.getKey();
            BranchBidCollectProperties.Branch cfg = e.getValue();
            if (!cfg.isEnabled() || !BranchBidCatalog.BRANCHES.containsKey(id)) {
                continue;
            }
            String cron = cfg.getCron() == null ? "" : cfg.getCron().trim();
            if (!StringUtils.hasText(cron) || "-".equals(cron)) {
                log.info("입찰 수집 스케줄 미지정: {} (cron 비움/-)", id);
                continue;
            }
            CronTrigger trigger = new CronTrigger(cron, KST.toZoneId());
            registrar.addCronTask(new CronTask(() -> {
                try {
                    collectService.collect(id);
                } catch (Exception ex) {
                    log.warn("스케줄 입찰 수집 실패: {}", id, ex);
                }
            }, trigger));
            log.info("입찰 수집 스케줄 등록: {} → {}", id, cron);
        }
    }

    @Override
    /** run-on-startup이 켜진 지회만 기동 시 수집한다. */
    public void run(ApplicationArguments args) {
        for (String id : BranchBidCatalog.BRANCHES.keySet()) {
            BranchBidCollectProperties.Branch cfg = properties.getBranches()
                    .getOrDefault(id, new BranchBidCollectProperties.Branch());
            if (!cfg.isEnabled() || !cfg.isRunOnStartup()) {
                continue;
            }
            try {
                log.info("기동 시 입찰 수집: {}", id);
                collectService.collect(id);
            } catch (Exception ex) {
                log.warn("기동 시 입찰 수집 실패: {}", id, ex);
            }
        }
    }
}
