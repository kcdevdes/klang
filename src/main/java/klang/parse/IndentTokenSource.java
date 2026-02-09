package klang.parse;

import klang.parse.gen.KlangLexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonToken;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenFactory;
import org.antlr.v4.runtime.TokenSource;

import java.util.ArrayDeque;
import java.util.Deque;

public final class IndentTokenSource implements TokenSource {
    private final TokenSource delegate;
    private final Deque<Token> pending = new ArrayDeque<>();
    private final Deque<Integer> indents = new ArrayDeque<>();
    private Token buffered;
    private Token lastToken;
    private boolean eofInjected;
    private Character indentChar;

    public IndentTokenSource(TokenSource delegate) {
        this.delegate = delegate;
        this.indents.push(0);
    }

    @Override
    public Token nextToken() {
        if (!pending.isEmpty()) {
            return pending.pollFirst();
        }

        Token token = pull();
        if (token.getType() == KlangLexer.NEWLINE) {
            processNewline(token);
            return pending.pollFirst();
        }
        if (token.getType() == Token.EOF) {
            processEof(token);
            return pending.pollFirst();
        }

        lastToken = token;
        return token;
    }

    private Token pull() {
        if (buffered != null) {
            Token token = buffered;
            buffered = null;
            return token;
        }
        return delegate.nextToken();
    }

    private Token peek() {
        if (buffered == null) {
            buffered = delegate.nextToken();
        }
        return buffered;
    }

    private void processNewline(Token newline) {
        pending.addLast(newline);

        Token next = peek();
        if (next.getType() == Token.EOF || next.getType() == KlangLexer.NEWLINE) {
            lastToken = newline;
            return;
        }

        int width = indentWidth(newline);
        int current = indents.peek();
        if (width > current) {
            indents.push(width);
            pending.addLast(synthetic(KlangLexer.INDENT, "<INDENT>", newline));
        } else if (width < current) {
            while (width < indents.peek()) {
                indents.pop();
                pending.addLast(synthetic(KlangLexer.DEDENT, "<DEDENT>", newline));
            }
            if (width != indents.peek()) {
                throw new IndentationException("잘못된 들여쓰기 수준입니다.", newline.getLine(), newline.getCharPositionInLine());
            }
        }
        lastToken = newline;
    }

    private void processEof(Token eof) {
        if (eofInjected) {
            pending.addLast(eof);
            return;
        }
        eofInjected = true;

        if (lastToken == null || lastToken.getType() != KlangLexer.NEWLINE) {
            pending.addLast(synthetic(KlangLexer.NEWLINE, "\n", eof));
        }

        while (indents.size() > 1) {
            indents.pop();
            pending.addLast(synthetic(KlangLexer.DEDENT, "<DEDENT>", eof));
        }

        pending.addLast(eof);
    }

    private int indentWidth(Token newline) {
        String text = newline.getText();
        int idx = text.lastIndexOf('\n');
        String indent = idx >= 0 ? text.substring(idx + 1) : "";
        if (indent.isEmpty()) {
            return 0;
        }

        boolean hasSpace = indent.indexOf(' ') >= 0;
        boolean hasTab = indent.indexOf('\t') >= 0;
        if (hasSpace && hasTab) {
            throw new IndentationException("탭/스페이스 혼용은 허용되지 않습니다.", newline.getLine(), newline.getCharPositionInLine());
        }

        char first = indent.charAt(0);
        if (first != ' ' && first != '\t') {
            throw new IndentationException("잘못된 들여쓰기 문자입니다.", newline.getLine(), newline.getCharPositionInLine());
        }

        for (int i = 0; i < indent.length(); i++) {
            if (indent.charAt(i) != first) {
                throw new IndentationException("같은 블록은 일관된 들여쓰기를 사용해야 합니다.", newline.getLine(), newline.getCharPositionInLine());
            }
        }

        if (indentChar == null) {
            indentChar = first;
        } else if (indentChar != first) {
            throw new IndentationException("탭/스페이스 혼용은 허용되지 않습니다.", newline.getLine(), newline.getCharPositionInLine());
        }

        return indent.length();
    }

    private Token synthetic(int type, String text, Token base) {
        CommonToken token = new CommonToken(type, text);
        token.setLine(base.getLine());
        token.setCharPositionInLine(base.getCharPositionInLine());
        token.setStartIndex(base.getStartIndex());
        token.setStopIndex(base.getStopIndex());
        return token;
    }

    @Override
    public int getLine() {
        return delegate.getLine();
    }

    @Override
    public int getCharPositionInLine() {
        return delegate.getCharPositionInLine();
    }

    @Override
    public CharStream getInputStream() {
        return delegate.getInputStream();
    }

    @Override
    public String getSourceName() {
        return delegate.getSourceName();
    }

    @Override
    public void setTokenFactory(TokenFactory<?> factory) {
        delegate.setTokenFactory(factory);
    }

    @Override
    public TokenFactory<?> getTokenFactory() {
        return delegate.getTokenFactory();
    }
}
