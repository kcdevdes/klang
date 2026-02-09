package klang.module;

import klang.error.SourceSpan;

import java.nio.file.Path;

public interface ModuleLoader {
    LoadedModule loadModule(Path requesterFile, String moduleName, SourceSpan span);
}
