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

/** 업로드 디렉터리의 이미지만 /assets/images/upload 경로로 연다. */
@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {

    /** 내려줄 수 있는 확장자 */
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final String uploadDir;
    private final String informDir;
    private final String cardnewsDir;

    public UploadResourceConfig(
            @Value("${file.upload-dir}") String uploadDir,
            @Value("${file.inform-dir}") String informDir,
            @Value("${file.cardnews-dir}") String cardnewsDir) {
        this.uploadDir = uploadDir;
        this.informDir = informDir;
        this.cardnewsDir = cardnewsDir;
    }

    /** 공지·카드뉴스는 전용 폴더, 나머지 업로드 URL은 기존 폴더에 연결한다. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        addUploadHandler(registry, informDir,
                "/assets/images/upload/BO015/**", "/intranet/assets/images/upload/BO015/**");
        addUploadHandler(registry, cardnewsDir,
                "/assets/images/upload/BO014/**", "/intranet/assets/images/upload/BO014/**");
        addUploadHandler(registry, uploadDir,
                "/assets/images/upload/**", "/intranet/assets/images/upload/**");
    }

    /** 폴더 하나를 업로드 URL 패턴에 붙이고, 기존과 같은 이미지 검사기를 쓴다. */
    private static void addUploadHandler(ResourceHandlerRegistry registry, String dir, String... patterns) {
        Path root = Paths.get(dir).toAbsolutePath().normalize();
        String location = root.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler(patterns)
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

    /** %, \, 널, .. 가 있으면 업로드 폴더 밖으로 새어 나갈 수 있다. */
    private static boolean unsafe(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.indexOf('%') >= 0
                || lower.indexOf('\\') >= 0
                || lower.indexOf('\0') >= 0
                || lower.contains("..");
    }

    /** 경로 조각이 . 또는 공백으로 끝나면 true */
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

    /** 허용된 이미지 경로만 파일을 연다. */
    private static final class UploadImageResolver extends PathResourceResolver {

        /** 검사에 실패하면 null이라 404가 된다. */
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
