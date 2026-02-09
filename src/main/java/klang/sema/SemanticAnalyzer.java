package klang.sema;

import klang.ast.Ast;
import klang.error.ErrorPhase;
import klang.error.KlangError;
import klang.error.SourceSpan;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SemanticAnalyzer {
    private static final Set<String> RESERVED = Set.of(
            "만약", "그밖에", "아니면", "동안", "반복", "안", "정의", "설계", "반환", "중단", "계속",
            "불러오기", "에서", "참", "거짓", "없음", "그리고", "또는", "아니다"
    );

    public Result analyze(Ast.Program program) {
        List<KlangError> errors = new ArrayList<>();
        Scope root = new Scope(null);
        Context context = new Context(root, false, false);

        for (Ast.Stmt stmt : program.statements()) {
            analyzeStmt(stmt, context, errors);
        }

        return new Result(errors.isEmpty() ? new ResolvedProgram(program) : null, List.copyOf(errors));
    }

    private void analyzeStmt(Ast.Stmt stmt, Context ctx, List<KlangError> errors) {
        if (stmt instanceof Ast.AssignStmt assignStmt) {
            analyzeAssign(assignStmt, ctx, errors);
            return;
        }
        if (stmt instanceof Ast.ConstDeclStmt constDeclStmt) {
            checkReserved(constDeclStmt.name(), constDeclStmt.span(), errors);
            analyzeExpr(constDeclStmt.value(), ctx, errors);
            Symbol current = ctx.scope.getLocal(constDeclStmt.name());
            if (current != null) {
                addError(errors, constDeclStmt.span(), "같은 스코프에서 이름을 다시 선언할 수 없습니다: " + constDeclStmt.name());
            } else {
                ctx.scope.define(new Symbol(constDeclStmt.name(), SymbolKind.CONST, false, constDeclStmt.span()));
            }
            return;
        }
        if (stmt instanceof Ast.ReturnStmt returnStmt) {
            if (!ctx.inFunction) {
                addError(errors, returnStmt.span(), "함수 밖에서는 반환을 사용할 수 없습니다.");
            }
            analyzeExpr(returnStmt.value(), ctx, errors);
            return;
        }
        if (stmt instanceof Ast.BreakStmt breakStmt) {
            if (!ctx.inLoop) {
                addError(errors, breakStmt.span(), "반복문 밖에서는 중단을 사용할 수 없습니다.");
            }
            return;
        }
        if (stmt instanceof Ast.ContinueStmt continueStmt) {
            if (!ctx.inLoop) {
                addError(errors, continueStmt.span(), "반복문 밖에서는 계속을 사용할 수 없습니다.");
            }
            return;
        }
        if (stmt instanceof Ast.ImportStmt importStmt) {
            checkReserved(importStmt.alias(), importStmt.span(), errors);
            Symbol local = ctx.scope.getLocal(importStmt.alias());
            if (local != null) {
                addError(errors, importStmt.span(), "불러오기 이름 충돌: " + importStmt.alias());
            } else {
                ctx.scope.define(new Symbol(importStmt.alias(), SymbolKind.IMPORT, true, importStmt.span()));
            }
            return;
        }
        if (stmt instanceof Ast.ExprStmt exprStmt) {
            analyzeExpr(exprStmt.expr(), ctx, errors);
            return;
        }
        if (stmt instanceof Ast.IfStmt ifStmt) {
            analyzeExpr(ifStmt.condition(), ctx, errors);
            analyzeBlock(ifStmt.thenBranch(), new Context(new Scope(ctx.scope), ctx.inFunction, ctx.inLoop), errors);
            for (Ast.IfBranch elif : ifStmt.elifBranches()) {
                analyzeExpr(elif.condition(), ctx, errors);
                analyzeBlock(elif.body(), new Context(new Scope(ctx.scope), ctx.inFunction, ctx.inLoop), errors);
            }
            analyzeBlock(ifStmt.elseBranch(), new Context(new Scope(ctx.scope), ctx.inFunction, ctx.inLoop), errors);
            return;
        }
        if (stmt instanceof Ast.WhileStmt whileStmt) {
            analyzeExpr(whileStmt.condition(), ctx, errors);
            analyzeBlock(whileStmt.body(), new Context(new Scope(ctx.scope), ctx.inFunction, true), errors);
            return;
        }
        if (stmt instanceof Ast.ForStmt forStmt) {
            analyzeExpr(forStmt.iterable(), ctx, errors);
            Scope loopScope = new Scope(ctx.scope);
            checkReserved(forStmt.variable(), forStmt.span(), errors);
            loopScope.define(new Symbol(forStmt.variable(), SymbolKind.VAR, true, forStmt.span()));
            analyzeBlock(forStmt.body(), new Context(loopScope, ctx.inFunction, true), errors);
            return;
        }
        if (stmt instanceof Ast.FuncDefStmt funcDefStmt) {
            checkReserved(funcDefStmt.name(), funcDefStmt.span(), errors);
            Symbol local = ctx.scope.getLocal(funcDefStmt.name());
            if (local != null && !local.mutable()) {
                addError(errors, funcDefStmt.span(), "불변 이름에 함수를 선언할 수 없습니다: " + funcDefStmt.name());
            } else {
                ctx.scope.define(new Symbol(funcDefStmt.name(), SymbolKind.FUNC, true, funcDefStmt.span()));
            }

            Scope fnScope = new Scope(ctx.scope);
            for (String param : funcDefStmt.params()) {
                checkReserved(param, funcDefStmt.span(), errors);
                if (fnScope.getLocal(param) != null) {
                    addError(errors, funcDefStmt.span(), "중복 매개변수: " + param);
                } else {
                    fnScope.define(new Symbol(param, SymbolKind.PARAM, true, funcDefStmt.span()));
                }
            }
            analyzeBlock(funcDefStmt.body(), new Context(fnScope, true, false), errors);
            return;
        }
        if (stmt instanceof Ast.ClassDefStmt classDefStmt) {
            checkReserved(classDefStmt.name(), classDefStmt.span(), errors);
            Symbol local = ctx.scope.getLocal(classDefStmt.name());
            if (local != null && !local.mutable()) {
                addError(errors, classDefStmt.span(), "불변 이름에 클래스를 선언할 수 없습니다: " + classDefStmt.name());
            } else {
                ctx.scope.define(new Symbol(classDefStmt.name(), SymbolKind.CLASS, true, classDefStmt.span()));
            }
            analyzeBlock(classDefStmt.body(), new Context(new Scope(ctx.scope), false, false), errors);
        }
    }

    private void analyzeAssign(Ast.AssignStmt stmt, Context ctx, List<KlangError> errors) {
        if (stmt.target() instanceof Ast.NameTarget nameTarget) {
            checkReserved(nameTarget.name(), nameTarget.span(), errors);
            Symbol local = ctx.scope.getLocal(nameTarget.name());
            if (local == null) {
                ctx.scope.define(new Symbol(nameTarget.name(), SymbolKind.VAR, true, stmt.span()));
            } else if (!local.mutable()) {
                addError(errors, stmt.span(), "상수는 재할당할 수 없습니다: " + nameTarget.name());
            }
        } else if (stmt.target() instanceof Ast.AttrTarget attrTarget) {
            analyzeExpr(attrTarget.receiver(), ctx, errors);
        }
        analyzeExpr(stmt.value(), ctx, errors);
    }

    private void analyzeBlock(List<Ast.Stmt> statements, Context ctx, List<KlangError> errors) {
        for (Ast.Stmt stmt : statements) {
            analyzeStmt(stmt, ctx, errors);
        }
    }

    private void analyzeExpr(Ast.Expr expr, Context ctx, List<KlangError> errors) {
        if (expr instanceof Ast.NameExpr nameExpr) {
            checkReserved(nameExpr.name(), nameExpr.span(), errors);
            return;
        }
        if (expr instanceof Ast.UnaryExpr unaryExpr) {
            analyzeExpr(unaryExpr.right(), ctx, errors);
            return;
        }
        if (expr instanceof Ast.BinaryExpr binaryExpr) {
            analyzeExpr(binaryExpr.left(), ctx, errors);
            analyzeExpr(binaryExpr.right(), ctx, errors);
            return;
        }
        if (expr instanceof Ast.LogicalExpr logicalExpr) {
            analyzeExpr(logicalExpr.left(), ctx, errors);
            analyzeExpr(logicalExpr.right(), ctx, errors);
            return;
        }
        if (expr instanceof Ast.AttrGetExpr attrGetExpr) {
            analyzeExpr(attrGetExpr.receiver(), ctx, errors);
            return;
        }
        if (expr instanceof Ast.PostfixCallSeedExpr seedExpr) {
            for (Ast.Expr arg : seedExpr.args()) {
                analyzeExpr(arg, ctx, errors);
            }
            analyzeExpr(seedExpr.callee(), ctx, errors);
            return;
        }
        if (expr instanceof Ast.PostfixCallChainExpr chainExpr) {
            analyzeExpr(chainExpr.seed(), ctx, errors);
            for (Ast.Expr callee : chainExpr.chainCallees()) {
                analyzeExpr(callee, ctx, errors);
            }
            return;
        }
        if (expr instanceof Ast.LegacyCtorCallExpr ctorCallExpr) {
            checkReserved(ctorCallExpr.name(), ctorCallExpr.span(), errors);
            for (Ast.Expr arg : ctorCallExpr.args()) {
                analyzeExpr(arg, ctx, errors);
            }
            return;
        }
        if (expr instanceof Ast.GroupingExpr groupingExpr) {
            analyzeExpr(groupingExpr.inner(), ctx, errors);
        }
    }

    private void checkReserved(String name, SourceSpan span, List<KlangError> errors) {
        if (RESERVED.contains(name)) {
            addError(errors, span, "예약어를 식별자로 사용할 수 없습니다: " + name);
        }
    }

    private void addError(List<KlangError> errors, SourceSpan span, String message) {
        errors.add(new KlangError(ErrorPhase.SEMA, span, message));
    }

    private record Context(Scope scope, boolean inFunction, boolean inLoop) {
    }

    public record Result(ResolvedProgram program, List<KlangError> errors) {
    }
}
