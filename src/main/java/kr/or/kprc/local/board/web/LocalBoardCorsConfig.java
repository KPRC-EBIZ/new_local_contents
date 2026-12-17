package kr.or.kprc.local.board.web;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class LocalBoardCorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public LocalBoardCorsConfig(@Value("${cors.allowed-origins:}") String allowedOrigins) {
        if (allowedOrigins == null || allowedOrigins.isBlank()) {
            this.allowedOrigins = new String[] {"*"};
        } else {
            this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
        }
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/local-notices")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type");
        registry.addMapping("/api/local-cards")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("POST")
                .allowedHeaders("Content-Type");
    }
}
