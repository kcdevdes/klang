package klang.api;

import java.io.PrintStream;

public record EngineOptions(
        boolean stopOnFirstError,
        PrintStream out,
        PrintStream err
) {
    public static EngineOptions defaults() {
        return new EngineOptions(false, System.out, System.err);
    }
}
