package klang.api;

import java.nio.file.Path;

public interface KlangEngine {
    ExecutionResult run(Path file, EngineOptions options);
}
