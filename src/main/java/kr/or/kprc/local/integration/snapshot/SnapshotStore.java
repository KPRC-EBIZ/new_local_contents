package kr.or.kprc.local.integration.snapshot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class SnapshotStore {

    private static final Logger log = LoggerFactory.getLogger(SnapshotStore.class);

    private final Path root;
    private final ObjectMapper mapper;
    private final ConcurrentHashMap<String, Cached> cache = new ConcurrentHashMap<>();

    public SnapshotStore(SnapshotProperties properties, ObjectMapper mapper) {
        this.root = Path.of(properties.getDir()).toAbsolutePath().normalize();
        this.mapper = mapper;
    }

    public Path root() {
        return root;
    }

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
            cache.put(relativePath, new Cached(mtime, node));
            return Optional.of(node);
        } catch (IOException ex) {
            log.warn("스냅샷 읽기 실패: {}", file, ex);
            return Optional.empty();
        }
    }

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

    public Optional<String> readRaw(String relativePath) {
        Path file = root.resolve(relativePath).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            log.warn("스냅샷 원문 읽기 실패: {}", file, ex);
            return Optional.empty();
        }
    }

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

    private record Cached(long mtime, JsonNode node) {
    }
}
