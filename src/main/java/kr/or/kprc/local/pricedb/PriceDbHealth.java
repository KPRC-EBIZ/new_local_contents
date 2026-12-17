package kr.or.kprc.local.pricedb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
public class PriceDbHealth {

    private static final Logger log = LoggerFactory.getLogger(PriceDbHealth.class);

    private final JdbcTemplate jdbc;

    public PriceDbHealth(@Qualifier("priceJdbcTemplate") JdbcTemplate priceJdbcTemplate) {
        this.jdbc = priceJdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void verifyReadOnly() {
        try {
            Integer one = jdbc.queryForObject("SELECT 1 FROM DUAL", Integer.class);
            if (one != null && one == 1) {
                log.info("PRICE DB 연결 확인(읽기 전용)에 성공했습니다.");
            } else {
                log.warn("PRICE DB 연결 확인 결과가 예상과 다릅니다.");
            }
        } catch (RuntimeException ex) {
            log.warn("PRICE DB 연결 확인에 실패했습니다.", ex);
        }
    }
}
