package klang.cli;

import klang.api.EngineOptions;
import klang.api.ExecutionResult;
import klang.api.KlangEngine;
import klang.api.KlangEngineImpl;
import klang.error.ErrorPhase;
import klang.error.KlangError;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 2 || !"run".equals(args[0])) {
            System.err.println("사용법: klang run <file.kl>");
            System.exit(1);
            return;
        }

        Path file = Path.of(args[1]).toAbsolutePath().normalize();
        KlangEngine engine = new KlangEngineImpl(Path.of("stdlib").toAbsolutePath().normalize());
        ExecutionResult result = engine.run(file, EngineOptions.defaults());

        if (result.success()) {
            System.exit(0);
            return;
        }

        for (KlangError error : result.errors()) {
            printError(error);
        }

        boolean hasRuntime = result.errors().stream().anyMatch(e -> e.phase() == ErrorPhase.RUNTIME);
        System.exit(hasRuntime ? 2 : 1);
    }

    private static void printError(KlangError error) {
        System.err.println(error.phase() + " 오류: " + error.message());
        System.err.println("at " + error.span().file() + ":" + error.span().line() + ":" + error.span().col());

        String line = loadLine(error.span().file(), error.span().line());
        if (!line.isEmpty()) {
            System.err.println(line);
            int caretPos = Math.max(1, error.span().col());
            System.err.println(" ".repeat(caretPos - 1) + "^");
        }
        System.err.println();
    }

    private static String loadLine(String file, int lineNumber) {
        try {
            List<String> lines = Files.readAllLines(Path.of(file), StandardCharsets.UTF_8);
            if (lineNumber < 1 || lineNumber > lines.size()) {
                return "";
            }
            return lines.get(lineNumber - 1);
        } catch (IOException e) {
            return "";
        }
    }
}
