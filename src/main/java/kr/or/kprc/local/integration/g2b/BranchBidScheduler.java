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

@Component
public class BranchBidScheduler implements SchedulingConfigurer, ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BranchBidScheduler.class);
    private static final TimeZone KST = TimeZone.getTimeZone("Asia/Seoul");

    private final BranchBidCollectProperties properties;
    private final BranchBidCollectService collectService;

    public BranchBidScheduler(BranchBidCollectProperties properties, BranchBidCollectService collectService) {
        this.properties = properties;
        this.collectService = collectService;
    }

    @Override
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
