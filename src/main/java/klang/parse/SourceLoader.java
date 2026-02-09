package klang.parse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;

public final class SourceLoader {
    private SourceLoader() {
    }

    public static SourceFile load(Path path) throws IOException {
        String raw = Files.readString(path, StandardCharsets.UTF_8);
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFC)
                .replace("\r\n", "\n")
                .replace("\r", "\n");
        return SourceFile.from(path, normalized);
    }
}
