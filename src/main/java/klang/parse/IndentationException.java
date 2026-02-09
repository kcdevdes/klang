package klang.parse;

public final class IndentationException extends RuntimeException {
    private final int line;
    private final int col;

    public IndentationException(String message, int line, int col) {
        super(message);
        this.line = line;
        this.col = col;
    }

    public int line() {
        return line;
    }

    public int col() {
        return col;
    }
}
