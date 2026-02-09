package klang.module;

import java.nio.file.Path;

@FunctionalInterface
public interface ModuleExecutor {
    LoadedModule execute(Path modulePath);
}
