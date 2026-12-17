package kr.or.kprc.local;

import kr.or.kprc.local.integration.api.ApiClientProperties;
import kr.or.kprc.local.integration.cpi.KosisCpiProperties;
import kr.or.kprc.local.integration.daejeon.DaejeonCollectProperties;
import kr.or.kprc.local.integration.g2b.BranchBidCollectProperties;
import kr.or.kprc.local.integration.news.NaverNewsProperties;
import kr.or.kprc.local.integration.snapshot.SnapshotProperties;
import kr.or.kprc.local.pricedb.PriceDbProperties;
import kr.or.kprc.local.webdb.WebDbProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@EnableScheduling
@EnableConfigurationProperties({
        ApiClientProperties.class,
        WebDbProperties.class,
        PriceDbProperties.class,
        SnapshotProperties.class,
        DaejeonCollectProperties.class,
        BranchBidCollectProperties.class,
        NaverNewsProperties.class,
        KosisCpiProperties.class
})
public class LocalContentApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(LocalContentApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(LocalContentApplication.class, args);
    }
}
