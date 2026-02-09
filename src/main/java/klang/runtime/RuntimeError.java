package klang.runtime;

import klang.error.SourceSpan;

public final class RuntimeError extends RuntimeException {
    private final SourceSpan span;

    public RuntimeError(String message, SourceSpan span) {
        super(message);
        this.span = span;
    }

    public SourceSpan span() {
        return span;
    }
}
