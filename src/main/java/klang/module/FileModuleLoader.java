package klang.module;

import klang.error.SourceSpan;
import klang.runtime.RuntimeError;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class FileModuleLoader implements ModuleLoader {
    private final Path stdlibDir;
    private final ModuleExecutor executor;
    private final Map<Path, LoadedModule> cache = new HashMap<>();
    private final Set<Path> loading = new HashSet<>();

    public FileModuleLoader(Path stdlibDir, ModuleExecutor executor) {
        this.stdlibDir = stdlibDir;
        this.executor = executor;
    }

    @Override
    public LoadedModule loadModule(Path requesterFile, String moduleName, SourceSpan span) {
        Path resolved = resolveModulePath(requesterFile, moduleName, span).toAbsolutePath().normalize();

        LoadedModule cached = cache.get(resolved);
        if (cached != null) {
            return cached;
        }

        if (!loading.add(resolved)) {
            throw new RuntimeError("순환 불러오기를 감지했습니다: " + moduleName, span);
        }

        try {
            LoadedModule loaded = executor.execute(resolved);
            cache.put(resolved, loaded);
            return loaded;
        } finally {
            loading.remove(resolved);
        }
    }

    private Path resolveModulePath(Path requesterFile, String moduleName, SourceSpan span) {
        String fileName = moduleName + ".kl";
        Path requesterDir = requesterFile.toAbsolutePath().normalize().getParent();
        if (requesterDir != null) {
            Path local = requesterDir.resolve(fileName);
            if (Files.exists(local)) {
                return local;
            }
        }

        Path std = stdlibDir.resolve(fileName);
        if (Files.exists(std)) {
            return std;
        }

        throw new RuntimeError("모듈을 찾을 수 없습니다: " + moduleName, span);
    }
}
