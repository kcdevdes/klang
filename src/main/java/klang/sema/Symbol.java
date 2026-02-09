package klang.sema;

import klang.error.SourceSpan;

public record Symbol(
        String name,
        SymbolKind kind,
        boolean mutable,
        SourceSpan declSpan
) {
}
