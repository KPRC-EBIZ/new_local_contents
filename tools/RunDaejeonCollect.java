import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/**
 * Standalone collect using compiled classes + local properties (no Spring Boot restart).
 * Usage from repo root after mvn compile:
 *   java -cp "target/classes;...deps" tools.RunDaejeonCollect
 */
public class RunDaejeonCollect {
    public static void main(String[] args) throws Exception {
        // Prefer invoking via Spring Boot app endpoint; this file is a placeholder note.
        System.out.println("Use: curl -X POST http://localhost:8080/internal/daejeon/collect");
    }
}
