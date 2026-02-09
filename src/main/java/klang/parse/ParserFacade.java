package klang.parse;

import klang.ast.Ast;
import klang.error.ErrorPhase;
import klang.error.KlangError;
import klang.error.SourceSpan;
import klang.parse.gen.KlangLexer;
import klang.parse.gen.KlangParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.util.ArrayList;
import java.util.List;

public final class ParserFacade {
    public ParseOutput parse(SourceFile sourceFile) {
        List<KlangError> errors = new ArrayList<>();

        try {
            KlangLexer lexer = new KlangLexer(CharStreams.fromString(sourceFile.text(), sourceFile.path().toString()));
            lexer.removeErrorListeners();
            lexer.addErrorListener(new SyntaxErrorCollector(sourceFile.path().toString(), ErrorPhase.LEX, errors));

            IndentTokenSource tokenSource = new IndentTokenSource(lexer);
            CommonTokenStream tokens = new CommonTokenStream(tokenSource);

            KlangParser parser = new KlangParser(tokens);
            parser.removeErrorListeners();
            parser.addErrorListener(new SyntaxErrorCollector(sourceFile.path().toString(), ErrorPhase.PARSE, errors));

            KlangParser.ProgramContext programContext = parser.program();
            if (!errors.isEmpty()) {
                return new ParseOutput(null, List.copyOf(errors));
            }

            AstBuilder builder = new AstBuilder(sourceFile.path().toString());
            Ast.Program program = builder.visitProgram(programContext);
            return new ParseOutput(program, List.copyOf(errors));
        } catch (IndentationException e) {
            SourceSpan span = new SourceSpan(sourceFile.path().toString(), e.line(), e.col() + 1, e.line(), e.col() + 2);
            errors.add(new KlangError(ErrorPhase.LEX, span, e.getMessage()));
            return new ParseOutput(null, List.copyOf(errors));
        }
    }
}
