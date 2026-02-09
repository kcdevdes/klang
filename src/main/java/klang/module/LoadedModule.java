package klang.module;

import klang.runtime.KValue;

import java.nio.file.Path;
import java.util.Map;

public record LoadedModule(Path path, Map<String, KValue> exports) {
}
