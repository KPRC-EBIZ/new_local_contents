package kr.or.kprc.local.pricedb;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class PriceDbConfig {

    @Bean(name = "priceDataSource")
    @ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
    DataSource priceDataSource(PriceDbProperties properties) {
        if (!properties.isConfigured()) {
            throw new IllegalStateException("kprc.price-db.enabled=true 이면 url과 username이 필요합니다.");
        }
        return DataSourceBuilder.create()
                .driverClassName("oracle.jdbc.OracleDriver")
                .url(properties.getUrl())
                .username(properties.getUsername())
                .password(properties.getPassword())
                .build();
    }

    @Bean(name = "priceJdbcTemplate")
    @ConditionalOnProperty(prefix = "kprc.price-db", name = "enabled", havingValue = "true")
    JdbcTemplate priceJdbcTemplate(@Qualifier("priceDataSource") DataSource priceDataSource) {
        return new JdbcTemplate(priceDataSource);
    }
}
