package kr.or.kprc.local.common.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/** 보드 push·수동 수집 POST는 공유 토큰 없이는 거절한다. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class InternalTokenFilter extends OncePerRequestFilter {

    /** 공유 토큰을 싣는 요청 헤더 이름 */
    public static final String HEADER = "X-KPRC-Internal-Token";

    /** 설정된 토큰. 비어 있으면 대상 POST는 전부 401. */
    private final String token;

    public InternalTokenFilter(@Value("${kprc.internal.token:}") String token) {
        this.token = token == null ? "" : token.trim();
    }

    /** POST이면서 /internal/**, /api/local-notices, /api/local-cards, /api/local-market, /api/local-analysis, /api/local-news 만 검사한다. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) {
            return true;
        }
        String path = path(request);
        return !path.startsWith("/internal/")
                && !"/api/local-notices".equals(path)
                && !"/api/local-cards".equals(path)
                && !"/api/local-market".equals(path)
                && !"/api/local-analysis".equals(path)
                && !"/api/local-news".equals(path);
    }

    /** 헤더 토큰이 일치하면 통과, 아니면 401. */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!matches(token, request.getHeader(HEADER))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        chain.doFilter(request, response);
    }

    /** 상수 시간 비교. 기대 토큰이 비어 있으면 실패. */
    static boolean matches(String expected, String actual) {
        if (!StringUtils.hasText(expected) || actual == null) {
            return false;
        }
        byte[] a = expected.getBytes(StandardCharsets.UTF_8);
        byte[] b = actual.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    /** 컨텍스트 경로를 뺀 요청 URI */
    private static String path(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        if (StringUtils.hasText(context) && uri.startsWith(context)) {
            return uri.substring(context.length());
        }
        return uri;
    }
}
