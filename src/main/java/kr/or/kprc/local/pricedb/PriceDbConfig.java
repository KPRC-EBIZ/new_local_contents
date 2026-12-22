package kr.or.kprc.local.pricedb;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/** 가격 DB용 Oracle DataSource와 JdbcTemplate. enabled=true 일 때만 등록. */
@Configuration
public class PriceDbConfig {

    /** url·username이 없으면 기동을 중단한다. */
    @Bean(name = "priceDataSource")
    @ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
    DataSource priceDataSource(PriceDbProperties properties) {
        if (!properties.isConfigured()) {
            throw new IllegalStateException("kprc.price-db.enabled=true 이면 url과 username이 필요합니다.");
        }
        DataSource dataSource = DataSourceBuilder.create()
                .driverClassName("oracle.jdbc.OracleDriver")
                .url(properties.getUrl())
                .username(properties.getUsername())
                .password(properties.getPassword())
                .build();
        // 가격 DB 연결은 조회만 한다.
        if (dataSource instanceof com.zaxxer.hikari.HikariDataSource hikari) {
            hikari.setReadOnly(true);
        }
        return dataSource;
    }

    /** 가격 조회 전용 JDBC */
    @Bean(name = "priceJdbcTemplate")
    @ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
    JdbcTemplate priceJdbcTemplate(@Qualifier("priceDataSource") DataSource priceDataSource) {
        return new JdbcTemplate(priceDataSource);
    }
}
