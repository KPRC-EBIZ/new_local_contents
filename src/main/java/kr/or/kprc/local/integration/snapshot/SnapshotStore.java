package kr.or.kprc.local.integration.snapshot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import kr.or.kprc.local.integration.g2b.G2bBidFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** 수집 JSON을 디스크에 두고, 수정 시각으로 읽기 캐시한다. */
@Component
public class SnapshotStore {

    private static final Logger log = LoggerFactory.getLogger(SnapshotStore.class);

    private final Path root;
    private final ObjectMapper mapper;
    private final ConcurrentHashMap<String, Cached> cache = new ConcurrentHashMap<>();

    /** 설정 디렉터리를 절대 경로로 잡아 루트로 쓴다. */
    public SnapshotStore(SnapshotProperties properties, ObjectMapper mapper) {
        this.root = Path.of(properties.getDir()).toAbsolutePath().normalize();
        this.mapper = mapper;
    }

    /** 스냅샷 루트 디렉터리. */
    public Path root() {
        return root;
    }

    /** JSON을 읽는다. 없거나 경로가 루트 밖이면 empty. 수정 시각이 같으면 캐시. */
    public Optional<JsonNode> read(String relativePath) {
        Path file = root.resolve(relativePath).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            long mtime = Files.getLastModifiedTime(file).toMillis();
            Cached hit = cache.get(relativePath);
            if (hit != null && hit.mtime == mtime) {
                return Optional.of(hit.node);
            }
            JsonNode node = mapper.readTree(Files.readString(file, StandardCharsets.UTF_8));
            if (isBidSnapshot(relativePath)) {
                node = G2bBidFilter.keepG2b(node, mapper);
            }
            cache.put(relativePath, new Cached(mtime, node));
            return Optional.of(node);
        } catch (IOException ex) {
            log.warn("스냅샷 읽기 실패: {}", file, ex);
            return Optional.empty();
        }
    }

    /** JSON을 임시 파일에 쓴 뒤 원자적으로 교체한다. */
    public void write(String relativePath, Object value) throws IOException {
        Path file = root.resolve(relativePath).normalize();
        if (!file.startsWith(root)) {
            throw new IOException("스냅샷 경로가 루트를 벗어납니다: " + relativePath);
        }
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), value);
        Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        cache.remove(relativePath);
    }

    /** 파일 원문. 파싱하지 않는다. */
    public Optional<String> readRaw(String relativePath) {
        Path file = root.resolve(relativePath).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            return Optional.of(isBidSnapshot(relativePath) ? G2bBidFilter.keepG2bJson(raw, mapper) : raw);
        } catch (IOException ex) {
            log.warn("스냅샷 원문 읽기 실패: {}", file, ex);
            return Optional.empty();
        }
    }

    /** 파일 수정 시각(epoch ms). 없으면 empty. */
    public Optional<Long> lastModified(String relativePath) {
        Path file = root.resolve(relativePath).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.getLastModifiedTime(file).toMillis());
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    /** 지회 입찰 스냅샷 경로인지. */
    private static boolean isBidSnapshot(String relativePath) {
        return relativePath.replace('\\', '/').endsWith("/bids.json");
    }

    /** 수정 시각과 파싱된 JSON. */
    private record Cached(long mtime, JsonNode node) {
    }
}
