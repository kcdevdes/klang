package klang.error;

public record KlangError(
        ErrorPhase phase,
        SourceSpan span,
        String message
) {
}
