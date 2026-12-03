package kr.or.kprc.local;

import kr.or.kprc.local.integration.api.ApiClientProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
@EnableConfigurationProperties(ApiClientProperties.class)
public class LocalContentApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(LocalContentApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(LocalContentApplication.class, args);
    }
}
