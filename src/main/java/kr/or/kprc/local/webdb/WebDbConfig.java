package kr.or.kprc.local.webdb;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/** WEB DB(Oracle) 데이터소스와 JdbcTemplate. kprc.web-db.enabled=true일 때만 만든다. */
@Configuration
public class WebDbConfig {

    /** Oracle 데이터소스. url·username이 없으면 기동을 멈춘다. */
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

    /** WEB DB 조회에 쓰는 JdbcTemplate. */
    @Bean(name = "webJdbcTemplate")
    @ConditionalOnProperty(prefix = "kprc.web-db", name = "enabled", havingValue = "true")
    JdbcTemplate webJdbcTemplate(@Qualifier("webDataSource") DataSource webDataSource) {
        return new JdbcTemplate(webDataSource);
    }
}
