package klang.parse;

import klang.ast.Ast;
import klang.error.SourceSpan;
import klang.parse.gen.KlangParser;
import klang.parse.gen.KlangParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public final class AstBuilder extends KlangParserBaseVisitor<Object> {
    private final String file;

    public AstBuilder(String file) {
        this.file = file;
    }

    @Override
    public Ast.Program visitProgram(KlangParser.ProgramContext ctx) {
        List<Ast.Stmt> statements = new ArrayList<>();
        for (KlangParser.StmtContext stmtCtx : ctx.stmt()) {
            statements.add((Ast.Stmt) visit(stmtCtx));
        }
        return new Ast.Program(List.copyOf(statements));
    }

    @Override
    public Ast.Stmt visitStmt(KlangParser.StmtContext ctx) {
        return ctx.simpleStmt() != null
                ? (Ast.Stmt) visit(ctx.simpleStmt())
                : (Ast.Stmt) visit(ctx.compoundStmt());
    }

    @Override
    public Ast.Stmt visitAssignStmt(KlangParser.AssignStmtContext ctx) {
        return new Ast.AssignStmt((Ast.Target) visit(ctx.target()), (Ast.Expr) visit(ctx.expr()), span(ctx));
    }

    @Override
    public Ast.Target visitTarget(KlangParser.TargetContext ctx) {
        if (ctx.name() != null) {
            return new Ast.NameTarget(ctx.name().getText(), span(ctx.name()));
        }

        List<KlangParser.NameContext> parts = ctx.attrExpr().name();
        Ast.Expr receiver = new Ast.NameExpr(parts.get(0).getText(), span(parts.get(0)));
        for (int i = 1; i < parts.size() - 1; i++) {
            receiver = new Ast.AttrGetExpr(receiver, parts.get(i).getText(), span(parts.get(i)));
        }
        return new Ast.AttrTarget(receiver, parts.get(parts.size() - 1).getText(), span(ctx));
    }

    @Override
    public Ast.Stmt visitConstStmt(KlangParser.ConstStmtContext ctx) {
        return new Ast.ConstDeclStmt(ctx.name().getText(), (Ast.Expr) visit(ctx.expr()), span(ctx));
    }

    @Override
    public Ast.Stmt visitReturnStmt(KlangParser.ReturnStmtContext ctx) {
        return new Ast.ReturnStmt((Ast.Expr) visit(ctx.expr()), span(ctx));
    }

    @Override
    public Ast.Stmt visitBreakStmt(KlangParser.BreakStmtContext ctx) {
        return new Ast.BreakStmt(span(ctx));
    }

    @Override
    public Ast.Stmt visitContinueStmt(KlangParser.ContinueStmtContext ctx) {
        return new Ast.ContinueStmt(span(ctx));
    }

    @Override
    public Ast.Stmt visitImportStmt(KlangParser.ImportStmtContext ctx) {
        String module = stripFromParticle(ctx.name(0).getText());
        String imported = stripObjectParticle(ctx.name(1).getText());
        String alias = imported;
        if (ctx.importAlias() != null) {
            alias = stripAliasParticle(ctx.importAlias().name().getText());
        }
        return new Ast.ImportStmt(module, imported, alias, span(ctx));
    }

    @Override
    public Ast.Stmt visitExprStmt(KlangParser.ExprStmtContext ctx) {
        return new Ast.ExprStmt((Ast.Expr) visit(ctx.expr()), span(ctx));
    }

    @Override
    public Ast.Stmt visitIfStmt(KlangParser.IfStmtContext ctx) {
        Ast.Expr condition = (Ast.Expr) visit(ctx.expr(0));
        List<Ast.Stmt> thenBranch = suiteToList(ctx.suite(0));

        List<Ast.IfBranch> elifBranches = new ArrayList<>();
        int elifCount = ctx.ELIF().size();
        for (int i = 0; i < elifCount; i++) {
            Ast.Expr elifCondition = (Ast.Expr) visit(ctx.expr(i + 1));
            List<Ast.Stmt> body = suiteToList(ctx.suite(i + 1));
            elifBranches.add(new Ast.IfBranch(elifCondition, body, span(ctx.suite(i + 1))));
        }

        List<Ast.Stmt> elseBranch = List.of();
        if (ctx.ELSE() != null) {
            elseBranch = suiteToList(ctx.suite(elifCount + 1));
        }

        return new Ast.IfStmt(condition, thenBranch, List.copyOf(elifBranches), elseBranch, span(ctx));
    }

    @Override
    public Ast.Stmt visitWhileStmt(KlangParser.WhileStmtContext ctx) {
        return new Ast.WhileStmt((Ast.Expr) visit(ctx.expr()), suiteToList(ctx.suite()), span(ctx));
    }

    @Override
    public Ast.Stmt visitForStmt(KlangParser.ForStmtContext ctx) {
        return new Ast.ForStmt((Ast.Expr) visit(ctx.expr()), ctx.name().getText(), suiteToList(ctx.suite()), span(ctx));
    }

    @Override
    public Ast.Stmt visitFuncDef(KlangParser.FuncDefContext ctx) {
        List<String> params = new ArrayList<>();
        if (ctx.paramList() != null) {
            for (KlangParser.NameContext nameContext : ctx.paramList().name()) {
                params.add(nameContext.getText());
            }
        }

        List<Ast.Stmt> body = ctx.funcBody().suite() != null
                ? suiteToList(ctx.funcBody().suite())
                : List.of(visitInlineReturn(ctx.funcBody().inlineReturn()));

        return new Ast.FuncDefStmt(ctx.name().getText(), List.copyOf(params), body, span(ctx));
    }

    @Override
    public Ast.ReturnStmt visitInlineReturn(KlangParser.InlineReturnContext ctx) {
        return new Ast.ReturnStmt((Ast.Expr) visit(ctx.expr()), span(ctx));
    }

    @Override
    public Ast.Stmt visitClassDef(KlangParser.ClassDefContext ctx) {
        return new Ast.ClassDefStmt(ctx.name().getText(), suiteToList(ctx.suite()), span(ctx));
    }

    @Override
    public Ast.Expr visitExpr(KlangParser.ExprContext ctx) {
        return (Ast.Expr) visit(ctx.logicOr());
    }

    @Override
    public Ast.Expr visitLogicOr(KlangParser.LogicOrContext ctx) {
        Ast.Expr expr = (Ast.Expr) visit(ctx.logicAnd(0));
        for (int i = 1; i < ctx.logicAnd().size(); i++) {
            expr = new Ast.LogicalExpr("또는", expr, (Ast.Expr) visit(ctx.logicAnd(i)), span(ctx));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitLogicAnd(KlangParser.LogicAndContext ctx) {
        Ast.Expr expr = (Ast.Expr) visit(ctx.comparison(0));
        for (int i = 1; i < ctx.comparison().size(); i++) {
            expr = new Ast.LogicalExpr("그리고", expr, (Ast.Expr) visit(ctx.comparison(i)), span(ctx));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitComparison(KlangParser.ComparisonContext ctx) {
        Ast.Expr expr = (Ast.Expr) visit(ctx.add(0));
        for (int i = 1; i < ctx.add().size(); i++) {
            expr = new Ast.BinaryExpr(ctx.compOp(i - 1).getText(), expr, (Ast.Expr) visit(ctx.add(i)), span(ctx));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitAdd(KlangParser.AddContext ctx) {
        Ast.Expr expr = (Ast.Expr) visit(ctx.mul(0));
        for (int i = 1; i < ctx.mul().size(); i++) {
            expr = new Ast.BinaryExpr(ctx.getChild((2 * i) - 1).getText(), expr, (Ast.Expr) visit(ctx.mul(i)), span(ctx));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitMul(KlangParser.MulContext ctx) {
        Ast.Expr expr = (Ast.Expr) visit(ctx.unary(0));
        for (int i = 1; i < ctx.unary().size(); i++) {
            expr = new Ast.BinaryExpr(ctx.getChild((2 * i) - 1).getText(), expr, (Ast.Expr) visit(ctx.unary(i)), span(ctx));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitUnary(KlangParser.UnaryContext ctx) {
        if (ctx.unary() != null) {
            return new Ast.UnaryExpr(ctx.getChild(0).getText(), (Ast.Expr) visit(ctx.unary()), span(ctx));
        }
        return (Ast.Expr) visit(ctx.postfix());
    }

    @Override
    public Ast.Expr visitPostfix(KlangParser.PostfixContext ctx) {
        if (ctx.seedCall() == null) {
            return (Ast.Expr) visit(ctx.member());
        }

        Ast.PostfixCallSeedExpr seed = (Ast.PostfixCallSeedExpr) visit(ctx.seedCall());
        if (ctx.callee().isEmpty()) {
            return seed;
        }

        List<Ast.Expr> chain = new ArrayList<>();
        for (KlangParser.CalleeContext callee : ctx.callee()) {
            chain.add((Ast.Expr) visit(callee));
        }
        return new Ast.PostfixCallChainExpr(seed, List.copyOf(chain), span(ctx));
    }

    @Override
    public Ast.Expr visitSeedCall(KlangParser.SeedCallContext ctx) {
        List<Ast.Expr> args = new ArrayList<>();
        if (ctx.argList() != null) {
            for (KlangParser.ExprContext arg : ctx.argList().expr()) {
                args.add((Ast.Expr) visit(arg));
            }
        }
        return new Ast.PostfixCallSeedExpr(List.copyOf(args), (Ast.Expr) visit(ctx.callee()), span(ctx));
    }

    @Override
    public Ast.Expr visitCallee(KlangParser.CalleeContext ctx) {
        return ctx.name() != null
                ? new Ast.NameExpr(ctx.name().getText(), span(ctx.name()))
                : (Ast.Expr) visit(ctx.attrExpr());
    }

    @Override
    public Ast.Expr visitMember(KlangParser.MemberContext ctx) {
        Ast.Expr expr = (Ast.Expr) visit(ctx.primary());
        for (KlangParser.NameContext nameContext : ctx.name()) {
            expr = new Ast.AttrGetExpr(expr, nameContext.getText(), span(nameContext));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitAttrExpr(KlangParser.AttrExprContext ctx) {
        Ast.Expr expr = new Ast.NameExpr(ctx.name(0).getText(), span(ctx.name(0)));
        for (int i = 1; i < ctx.name().size(); i++) {
            expr = new Ast.AttrGetExpr(expr, ctx.name(i).getText(), span(ctx.name(i)));
        }
        return expr;
    }

    @Override
    public Ast.Expr visitPrimary(KlangParser.PrimaryContext ctx) {
        if (ctx.literal() != null) {
            return (Ast.Expr) visit(ctx.literal());
        }
        if (ctx.legacyCtorCall() != null) {
            return (Ast.Expr) visit(ctx.legacyCtorCall());
        }
        if (ctx.name() != null) {
            return new Ast.NameExpr(ctx.name().getText(), span(ctx.name()));
        }
        return new Ast.GroupingExpr((Ast.Expr) visit(ctx.expr()), span(ctx));
    }

    @Override
    public Ast.Expr visitLegacyCtorCall(KlangParser.LegacyCtorCallContext ctx) {
        List<Ast.Expr> args = new ArrayList<>();
        if (ctx.argList() != null) {
            for (KlangParser.ExprContext arg : ctx.argList().expr()) {
                args.add((Ast.Expr) visit(arg));
            }
        }
        return new Ast.LegacyCtorCallExpr(ctx.name().getText(), List.copyOf(args), span(ctx));
    }

    @Override
    public Ast.Expr visitLiteral(KlangParser.LiteralContext ctx) {
        if (ctx.NUMBER() != null) {
            return new Ast.LiteralExpr(ctx.NUMBER().getText(), Ast.LiteralType.NUMBER, span(ctx));
        }
        if (ctx.STRING() != null) {
            return new Ast.LiteralExpr(unescape(ctx.STRING().getText()), Ast.LiteralType.STRING, span(ctx));
        }
        if (ctx.TRUE() != null) {
            return new Ast.LiteralExpr(Boolean.TRUE, Ast.LiteralType.BOOLEAN, span(ctx));
        }
        if (ctx.FALSE() != null) {
            return new Ast.LiteralExpr(Boolean.FALSE, Ast.LiteralType.BOOLEAN, span(ctx));
        }
        return new Ast.LiteralExpr(null, Ast.LiteralType.NULL, span(ctx));
    }

    private List<Ast.Stmt> suiteToList(KlangParser.SuiteContext ctx) {
        List<Ast.Stmt> statements = new ArrayList<>();
        for (KlangParser.StmtContext stmtContext : ctx.stmt()) {
            statements.add((Ast.Stmt) visit(stmtContext));
        }
        return List.copyOf(statements);
    }

    private String unescape(String raw) {
        String body = raw.substring(1, raw.length() - 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            if (i + 1 >= body.length()) {
                sb.append('\\');
                break;
            }
            char next = body.charAt(++i);
            switch (next) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append('\t');
                case '"' -> sb.append('"');
                case '\\' -> sb.append('\\');
                default -> {
                    sb.append('\\');
                    sb.append(next);
                }
            }
        }
        return sb.toString();
    }

    private String stripObjectParticle(String raw) {
        if (raw.length() > 1 && (raw.endsWith("을") || raw.endsWith("를"))) {
            return raw.substring(0, raw.length() - 1);
        }
        return raw;
    }

    private String stripFromParticle(String raw) {
        if (raw.length() > 2 && raw.endsWith("에서")) {
            return raw.substring(0, raw.length() - 2);
        }
        return raw;
    }

    private String stripAliasParticle(String raw) {
        if (raw.length() > 2 && raw.endsWith("으로")) {
            return raw.substring(0, raw.length() - 2);
        }
        return raw;
    }

    private SourceSpan span(ParserRuleContext ctx) {
        Token start = ctx.getStart();
        Token stop = ctx.getStop() == null ? start : ctx.getStop();
        int stopLength = stop.getText() == null ? 1 : stop.getText().length();
        return new SourceSpan(
                file,
                start.getLine(),
                start.getCharPositionInLine() + 1,
                stop.getLine(),
                stop.getCharPositionInLine() + stopLength + 1
        );
    }
}
