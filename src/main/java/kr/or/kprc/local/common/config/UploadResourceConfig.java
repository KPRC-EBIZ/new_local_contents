package kr.or.kprc.local.common.config;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import org.springframework.web.servlet.resource.ResourceResolverChain;

@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final String uploadDir;

    public UploadResourceConfig(@Value("${file.upload-dir}") String uploadDir) {
        this.uploadDir = uploadDir;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        String location = root.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/assets/images/upload/**", "/intranet/assets/images/upload/**")
                .addResourceLocations(location)
                .resourceChain(false)
                .addResolver(new UploadImageResolver());
    }

    /** % .. \ 와 끝 공백·점은 업로드 폴더 밖 파일로 이어질 수 있다. */
    static boolean allowedUploadImage(String rawUri, String requestPath) {
        if (rawUri == null || requestPath == null || requestPath.isBlank()) {
            return false;
        }
        if (unsafe(rawUri) || unsafe(requestPath) || badSegment(rawUri) || badSegment(requestPath)) {
            return false;
        }
        String relative = requestPath.replace('\\', '/');
        while (relative.startsWith("/")) {
            relative = relative.substring(1);
        }
        int slash = relative.lastIndexOf('/');
        int dot = relative.lastIndexOf('.');
        if (dot < 0 || dot <= slash || dot == relative.length() - 1) {
            return false;
        }
        String ext = relative.substring(dot + 1).toLowerCase(Locale.ROOT);
        return IMAGE_EXTENSIONS.contains(ext);
    }

    private static boolean unsafe(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.indexOf('%') >= 0
                || lower.indexOf('\\') >= 0
                || lower.indexOf('\0') >= 0
                || lower.contains("..");
    }

    private static boolean badSegment(String value) {
        for (String segment : value.replace('\\', '/').split("/")) {
            if (segment.isEmpty()) {
                continue;
            }
            char last = segment.charAt(segment.length() - 1);
            if (last == '.' || Character.isWhitespace(last)) {
                return true;
            }
        }
        return false;
    }

    private static final class UploadImageResolver extends PathResourceResolver {

        @Override
        protected Resource resolveResourceInternal(HttpServletRequest request, String requestPath,
                List<? extends Resource> locations, ResourceResolverChain chain) {
            String raw = request == null ? null : request.getRequestURI();
            if (!allowedUploadImage(raw, requestPath)) {
                return null;
            }
            return super.resolveResourceInternal(request, requestPath, locations, chain);
        }
    }
}
