package klang.ast;

import klang.error.SourceSpan;

import java.util.List;

public final class Ast {
    private Ast() {
    }

    public record Program(List<Stmt> statements) {
    }

    public interface Node {
        SourceSpan span();
    }

    public sealed interface Stmt extends Node permits
            AssignStmt,
            ConstDeclStmt,
            ReturnStmt,
            BreakStmt,
            ContinueStmt,
            ImportStmt,
            ExprStmt,
            IfStmt,
            WhileStmt,
            ForStmt,
            FuncDefStmt,
            ClassDefStmt {
    }

    public sealed interface Expr extends Node permits
            LiteralExpr,
            NameExpr,
            UnaryExpr,
            BinaryExpr,
            LogicalExpr,
            AttrGetExpr,
            PostfixCallSeedExpr,
            PostfixCallChainExpr,
            LegacyCtorCallExpr,
            GroupingExpr {
    }

    public sealed interface Target extends Node permits NameTarget, AttrTarget {
    }

    public enum LiteralType {
        NUMBER,
        STRING,
        BOOLEAN,
        NULL
    }

    public record NameTarget(String name, SourceSpan span) implements Target {
    }

    public record AttrTarget(Expr receiver, String attribute, SourceSpan span) implements Target {
    }

    public record AssignStmt(Target target, Expr value, SourceSpan span) implements Stmt {
    }

    public record ConstDeclStmt(String name, Expr value, SourceSpan span) implements Stmt {
    }

    public record ReturnStmt(Expr value, SourceSpan span) implements Stmt {
    }

    public record BreakStmt(SourceSpan span) implements Stmt {
    }

    public record ContinueStmt(SourceSpan span) implements Stmt {
    }

    public record ImportStmt(String module, String name, String alias, SourceSpan span) implements Stmt {
    }

    public record ExprStmt(Expr expr, SourceSpan span) implements Stmt {
    }

    public record IfBranch(Expr condition, List<Stmt> body, SourceSpan span) {
    }

    public record IfStmt(
            Expr condition,
            List<Stmt> thenBranch,
            List<IfBranch> elifBranches,
            List<Stmt> elseBranch,
            SourceSpan span
    ) implements Stmt {
    }

    public record WhileStmt(Expr condition, List<Stmt> body, SourceSpan span) implements Stmt {
    }

    public record ForStmt(Expr iterable, String variable, List<Stmt> body, SourceSpan span) implements Stmt {
    }

    public record FuncDefStmt(String name, List<String> params, List<Stmt> body, SourceSpan span) implements Stmt {
    }

    public record ClassDefStmt(String name, List<Stmt> body, SourceSpan span) implements Stmt {
    }

    public record LiteralExpr(Object value, LiteralType type, SourceSpan span) implements Expr {
    }

    public record NameExpr(String name, SourceSpan span) implements Expr {
    }

    public record UnaryExpr(String op, Expr right, SourceSpan span) implements Expr {
    }

    public record BinaryExpr(String op, Expr left, Expr right, SourceSpan span) implements Expr {
    }

    public record LogicalExpr(String op, Expr left, Expr right, SourceSpan span) implements Expr {
    }

    public record AttrGetExpr(Expr receiver, String attribute, SourceSpan span) implements Expr {
    }

    public record PostfixCallSeedExpr(List<Expr> args, Expr callee, SourceSpan span) implements Expr {
    }

    public record PostfixCallChainExpr(PostfixCallSeedExpr seed, List<Expr> chainCallees, SourceSpan span) implements Expr {
    }

    public record LegacyCtorCallExpr(String name, List<Expr> args, SourceSpan span) implements Expr {
    }

    public record GroupingExpr(Expr inner, SourceSpan span) implements Expr {
    }
}
