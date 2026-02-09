package klang.error;

public record SourceSpan(
        String file,
        int line,
        int col,
        int endLine,
        int endCol
) {
    public static SourceSpan unknown(String file) {
        return new SourceSpan(file, 1, 0, 1, 0);
    }
}
