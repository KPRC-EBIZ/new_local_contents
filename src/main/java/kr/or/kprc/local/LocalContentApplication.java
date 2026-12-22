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

/**
 * 로컬 콘텐츠 진입점.
 * 기본 DataSource 자동설정은 끄고, 가격·웹 DB는 각 설정으로만 연다.
 */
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

    /** 외장 톰캣 WAR 배포 시 이 클래스를 소스로 지정한다. */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(LocalContentApplication.class);
    }
 
    /** 내장 서버로 기동한다. */
    public static void main(String[] args) {
        SpringApplication.run(LocalContentApplication.class, args);
    }
}
