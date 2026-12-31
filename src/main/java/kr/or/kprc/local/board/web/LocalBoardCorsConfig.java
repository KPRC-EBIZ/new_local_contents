package kr.or.kprc.local.board.web;

import java.util.Arrays;
import kr.or.kprc.local.common.config.InternalTokenFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 로컬 공지·카드 수신 API의 CORS. 허용 출처가 있을 때만 POST를 연다. */
@Configuration
public class LocalBoardCorsConfig implements WebMvcConfigurer {

    /** 쉼표로 나눈 cors.allowed-origins. 비어 있으면 CORS를 열지 않는다. */
    private final String[] allowedOrigins;

    /** 허용 출처 문자열을 나누고 공백·빈 항목을 뺀다. */
    public LocalBoardCorsConfig(@Value("${cors.allowed-origins:}") String allowedOrigins) {
        if (allowedOrigins == null || allowedOrigins.isBlank()) {
            this.allowedOrigins = new String[0];
        } else {
            this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
        }
    }

    /** 공지·카드 수신 경로에 POST CORS를 등록한다. */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (allowedOrigins.length == 0) {
            return;
        }
        registry.addMapping("/api/local-notices")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type", InternalTokenFilter.HEADER);
        registry.addMapping("/api/local-cards")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type", InternalTokenFilter.HEADER);
        registry.addMapping("/api/local-market")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type", InternalTokenFilter.HEADER);
        registry.addMapping("/api/local-analysis")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type", InternalTokenFilter.HEADER);
        registry.addMapping("/api/local-news")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type", InternalTokenFilter.HEADER);
    }
}
