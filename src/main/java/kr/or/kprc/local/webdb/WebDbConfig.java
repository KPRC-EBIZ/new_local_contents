package kr.or.kprc.local.webdb;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class WebDbConfig {

    @Bean(name = "webDataSource")
    @ConditionalOnProperty(prefix = "kprc.web-db", name = "enabled", havingValue = "true")
    DataSource webDataSource(WebDbProperties properties) {
        if (!properties.isConfigured()) {
            throw new IllegalStateException("kprc.web-db.enabled=true 이면 url과 username이 필요합니다.");
        }
        return DataSourceBuilder.create()
                .driverClassName("oracle.jdbc.OracleDriver")
                .url(properties.getUrl())
                .username(properties.getUsername())
                .password(properties.getPassword())
                .build();
    }

    @Bean(name = "webJdbcTemplate")
    @ConditionalOnProperty(prefix = "kprc.web-db", name = "enabled", havingValue = "true")
    JdbcTemplate webJdbcTemplate(@Qualifier("webDataSource") DataSource webDataSource) {
        return new JdbcTemplate(webDataSource);
    }
}
