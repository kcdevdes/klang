package klang.parse;

import klang.error.ErrorPhase;
import klang.error.KlangError;
import klang.error.SourceSpan;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.List;

public final class SyntaxErrorCollector extends BaseErrorListener {
    private final String file;
    private final ErrorPhase phase;
    private final List<KlangError> errors;

    public SyntaxErrorCollector(String file, ErrorPhase phase, List<KlangError> errors) {
        this.file = file;
        this.phase = phase;
        this.errors = errors;
    }

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        SourceSpan span = new SourceSpan(file, line, charPositionInLine, line, charPositionInLine + 1);
        errors.add(new KlangError(phase, span, msg));
    }
}
