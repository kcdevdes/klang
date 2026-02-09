package klang.runtime;

import klang.ast.Ast;
import klang.error.SourceSpan;
import klang.module.LoadedModule;
import klang.module.ModuleLoader;

import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Interpreter {
    private final ModuleLoader moduleLoader;
    private final Path currentFile;
    private Environment environment;

    public Interpreter(Environment environment, ModuleLoader moduleLoader, Path currentFile) {
        this.environment = environment;
        this.moduleLoader = moduleLoader;
        this.currentFile = currentFile;
    }

    public void executeProgram(Ast.Program program) {
        for (Ast.Stmt stmt : program.statements()) {
            executeStmt(stmt);
        }
    }

    public void executeBlock(List<Ast.Stmt> statements, Environment blockEnv) {
        Environment previous = this.environment;
        try {
            this.environment = blockEnv;
            for (Ast.Stmt stmt : statements) {
                executeStmt(stmt);
            }
        } finally {
            this.environment = previous;
        }
    }

    public String stringify(KValue value) {
        if (value instanceof KStringValue s) {
            return s.value();
        }
        return value.toString();
    }

    private void executeStmt(Ast.Stmt stmt) {
        if (stmt instanceof Ast.AssignStmt assignStmt) {
            KValue value = eval(assignStmt.value());
            assign(assignStmt.target(), value, assignStmt.span());
            return;
        }
        if (stmt instanceof Ast.ConstDeclStmt constDeclStmt) {
            KValue value = eval(constDeclStmt.value());
            if (environment.hasLocal(constDeclStmt.name())) {
                throw new RuntimeError("같은 스코프 이름을 다시 선언할 수 없습니다: " + constDeclStmt.name(), constDeclStmt.span());
            }
            environment.define(constDeclStmt.name(), value, false);
            return;
        }
        if (stmt instanceof Ast.ReturnStmt returnStmt) {
            throw new ReturnSignal(eval(returnStmt.value()));
        }
        if (stmt instanceof Ast.BreakStmt) {
            throw new BreakSignal();
        }
        if (stmt instanceof Ast.ContinueStmt) {
            throw new ContinueSignal();
        }
        if (stmt instanceof Ast.ImportStmt importStmt) {
            executeImport(importStmt);
            return;
        }
        if (stmt instanceof Ast.ExprStmt exprStmt) {
            eval(exprStmt.expr());
            return;
        }
        if (stmt instanceof Ast.IfStmt ifStmt) {
            if (isTruthy(eval(ifStmt.condition()))) {
                for (Ast.Stmt branchStmt : ifStmt.thenBranch()) {
                    executeStmt(branchStmt);
                }
                return;
            }
            for (Ast.IfBranch elif : ifStmt.elifBranches()) {
                if (isTruthy(eval(elif.condition()))) {
                    for (Ast.Stmt branchStmt : elif.body()) {
                        executeStmt(branchStmt);
                    }
                    return;
                }
            }
            for (Ast.Stmt elseStmt : ifStmt.elseBranch()) {
                executeStmt(elseStmt);
            }
            return;
        }
        if (stmt instanceof Ast.WhileStmt whileStmt) {
            while (isTruthy(eval(whileStmt.condition()))) {
                try {
                    for (Ast.Stmt bodyStmt : whileStmt.body()) {
                        executeStmt(bodyStmt);
                    }
                } catch (ContinueSignal ignored) {
                } catch (BreakSignal ignored) {
                    break;
                }
            }
            return;
        }
        if (stmt instanceof Ast.ForStmt forStmt) {
            KValue iterableValue = eval(forStmt.iterable());
            for (KValue item : toIterable(iterableValue, forStmt.span())) {
                environment.setLocal(forStmt.variable(), item, forStmt.span());
                try {
                    for (Ast.Stmt bodyStmt : forStmt.body()) {
                        executeStmt(bodyStmt);
                    }
                } catch (ContinueSignal ignored) {
                } catch (BreakSignal ignored) {
                    break;
                }
            }
            return;
        }
        if (stmt instanceof Ast.FuncDefStmt funcDefStmt) {
            KFunctionValue function = new KFunctionValue(funcDefStmt.name(), funcDefStmt.params(), funcDefStmt.body(), environment);
            environment.setLocal(funcDefStmt.name(), function, funcDefStmt.span());
            return;
        }
        if (stmt instanceof Ast.ClassDefStmt classDefStmt) {
            KClassValue classValue = buildClass(classDefStmt);
            environment.setLocal(classDefStmt.name(), classValue, classDefStmt.span());
        }
    }

    private void executeImport(Ast.ImportStmt stmt) {
        if (environment.hasLocal(stmt.alias())) {
            throw new RuntimeError("불러오기 이름 충돌: " + stmt.alias(), stmt.span());
        }

        LoadedModule module = moduleLoader.loadModule(currentFile, stmt.module(), stmt.span());
        KValue imported = module.exports().get(stmt.name());
        if (imported == null) {
            throw new RuntimeError("모듈에 이름이 없습니다: " + stmt.module() + "." + stmt.name(), stmt.span());
        }

        environment.define(stmt.alias(), imported, true);
    }

    private KClassValue buildClass(Ast.ClassDefStmt stmt) {
        Environment classEnv = new Environment(environment);
        Map<String, KValue> defaults = new java.util.HashMap<>();
        Map<String, KFunctionValue> methods = new java.util.HashMap<>();

        Environment previous = environment;
        environment = classEnv;
        try {
            for (Ast.Stmt bodyStmt : stmt.body()) {
                if (bodyStmt instanceof Ast.FuncDefStmt fn) {
                    KFunctionValue method = new KFunctionValue(fn.name(), fn.params(), fn.body(), classEnv);
                    methods.put(fn.name(), method);
                    classEnv.define(fn.name(), method, false);
                    continue;
                }
                if (bodyStmt instanceof Ast.AssignStmt assignStmt && assignStmt.target() instanceof Ast.NameTarget nameTarget) {
                    KValue value = eval(assignStmt.value());
                    defaults.put(nameTarget.name(), value);
                    classEnv.setLocal(nameTarget.name(), value, assignStmt.span());
                    continue;
                }
                if (bodyStmt instanceof Ast.ConstDeclStmt constStmt) {
                    KValue value = eval(constStmt.value());
                    defaults.put(constStmt.name(), value);
                    classEnv.define(constStmt.name(), value, false);
                    continue;
                }
                executeStmt(bodyStmt);
            }
        } finally {
            environment = previous;
        }

        return new KClassValue(stmt.name(), Map.copyOf(defaults), Map.copyOf(methods));
    }

    private void assign(Ast.Target target, KValue value, SourceSpan span) {
        if (target instanceof Ast.NameTarget nameTarget) {
            environment.setLocal(nameTarget.name(), value, span);
            return;
        }

        Ast.AttrTarget attrTarget = (Ast.AttrTarget) target;
        KValue receiver = eval(attrTarget.receiver());
        if (receiver instanceof KInstanceValue instanceValue) {
            instanceValue.fields().put(attrTarget.attribute(), value);
            return;
        }
        throw new RuntimeError("속성 대입 대상이 아닙니다.", span);
    }

    private KValue eval(Ast.Expr expr) {
        if (expr instanceof Ast.LiteralExpr literalExpr) {
            return literalToValue(literalExpr);
        }
        if (expr instanceof Ast.NameExpr nameExpr) {
            return environment.get(nameExpr.name(), nameExpr.span());
        }
        if (expr instanceof Ast.UnaryExpr unaryExpr) {
            KValue right = eval(unaryExpr.right());
            return evalUnary(unaryExpr.op(), right, unaryExpr.span());
        }
        if (expr instanceof Ast.BinaryExpr binaryExpr) {
            KValue left = eval(binaryExpr.left());
            KValue right = eval(binaryExpr.right());
            return evalBinary(binaryExpr.op(), left, right, binaryExpr.span());
        }
        if (expr instanceof Ast.LogicalExpr logicalExpr) {
            if ("그리고".equals(logicalExpr.op())) {
                KValue left = eval(logicalExpr.left());
                if (!isTruthy(left)) {
                    return new KBooleanValue(false);
                }
                return new KBooleanValue(isTruthy(eval(logicalExpr.right())));
            }
            KValue left = eval(logicalExpr.left());
            if (isTruthy(left)) {
                return new KBooleanValue(true);
            }
            return new KBooleanValue(isTruthy(eval(logicalExpr.right())));
        }
        if (expr instanceof Ast.AttrGetExpr attrGetExpr) {
            KValue receiver = eval(attrGetExpr.receiver());
            return getAttr(receiver, attrGetExpr.attribute(), attrGetExpr.span());
        }
        if (expr instanceof Ast.PostfixCallSeedExpr seedExpr) {
            List<KValue> args = evalArgs(seedExpr.args());
            return invokeCallee(seedExpr.callee(), args, seedExpr.span());
        }
        if (expr instanceof Ast.PostfixCallChainExpr chainExpr) {
            KValue current = eval(chainExpr.seed());
            for (Ast.Expr callee : chainExpr.chainCallees()) {
                current = invokeCallee(callee, List.of(current), callee.span());
            }
            return current;
        }
        if (expr instanceof Ast.LegacyCtorCallExpr ctorCallExpr) {
            KValue callee = environment.get(ctorCallExpr.name(), ctorCallExpr.span());
            if (!(callee instanceof KClassValue klass)) {
                throw new RuntimeError("Python식 호출은 클래스에만 허용됩니다: " + ctorCallExpr.name(), ctorCallExpr.span());
            }
            return klass.call(this, evalArgs(ctorCallExpr.args()), ctorCallExpr.span());
        }
        if (expr instanceof Ast.GroupingExpr groupingExpr) {
            return eval(groupingExpr.inner());
        }

        throw new RuntimeError("알 수 없는 표현식입니다.", expr.span());
    }

    private List<KValue> evalArgs(List<Ast.Expr> args) {
        List<KValue> values = new ArrayList<>(args.size());
        for (Ast.Expr arg : args) {
            values.add(eval(arg));
        }
        return values;
    }

    private KValue invokeCallee(Ast.Expr calleeExpr, List<KValue> args, SourceSpan span) {
        KValue callee;

        if (calleeExpr instanceof Ast.NameExpr nameExpr) {
            KValue methodCandidate = resolveMethodOnFirstArg(args, nameExpr.name());
            callee = methodCandidate != null ? methodCandidate : environment.get(nameExpr.name(), span);
        } else {
            callee = eval(calleeExpr);
        }

        if (!(callee instanceof CallableValue callableValue)) {
            throw new RuntimeError("호출 불가능한 값입니다: " + stringify(callee), span);
        }
        return callableValue.call(this, args, span);
    }

    private KValue resolveMethodOnFirstArg(List<KValue> args, String name) {
        if (args.isEmpty()) {
            return null;
        }
        KValue first = args.get(0);
        if (first instanceof KInstanceValue instanceValue) {
            return instanceValue.klass().methods().get(name);
        }
        return null;
    }

    private KValue getAttr(KValue receiver, String attribute, SourceSpan span) {
        if (receiver instanceof KInstanceValue instanceValue) {
            if (instanceValue.fields().containsKey(attribute)) {
                return instanceValue.fields().get(attribute);
            }
            KFunctionValue method = instanceValue.klass().methods().get(attribute);
            if (method != null) {
                return new KBoundMethodValue(instanceValue, method);
            }
            throw new RuntimeError("존재하지 않는 속성입니다: " + attribute, span);
        }
        throw new RuntimeError("속성 접근이 불가능한 타입입니다: " + receiver.typeName(), span);
    }

    private KValue evalUnary(String op, KValue right, SourceSpan span) {
        return switch (op) {
            case "-" -> new KNumberValue(numberOf(right, span).negate());
            case "아니다" -> new KBooleanValue(!isTruthy(right));
            default -> throw new RuntimeError("지원되지 않는 단항 연산자: " + op, span);
        };
    }

    private KValue evalBinary(String op, KValue left, KValue right, SourceSpan span) {
        return switch (op) {
            case "+" -> plus(left, right, span);
            case "-" -> new KNumberValue(numberOf(left, span).subtract(numberOf(right, span)));
            case "*" -> new KNumberValue(numberOf(left, span).multiply(numberOf(right, span)));
            case "/" -> divide(left, right, span);
            case "%" -> new KNumberValue(numberOf(left, span).remainder(numberOf(right, span)));
            case "==" -> new KBooleanValue(equalsValue(left, right));
            case "!=" -> new KBooleanValue(!equalsValue(left, right));
            case "<" -> new KBooleanValue(numberOf(left, span).compareTo(numberOf(right, span)) < 0);
            case "<=" -> new KBooleanValue(numberOf(left, span).compareTo(numberOf(right, span)) <= 0);
            case ">" -> new KBooleanValue(numberOf(left, span).compareTo(numberOf(right, span)) > 0);
            case ">=" -> new KBooleanValue(numberOf(left, span).compareTo(numberOf(right, span)) >= 0);
            default -> throw new RuntimeError("지원되지 않는 이항 연산자: " + op, span);
        };
    }

    private KValue plus(KValue left, KValue right, SourceSpan span) {
        if (left instanceof KNumberValue && right instanceof KNumberValue) {
            return new KNumberValue(numberOf(left, span).add(numberOf(right, span)));
        }
        return new KStringValue(stringify(left) + stringify(right));
    }

    private KValue divide(KValue left, KValue right, SourceSpan span) {
        BigDecimal denominator = numberOf(right, span);
        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
            throw new RuntimeError("0으로 나눌 수 없습니다.", span);
        }
        return new KNumberValue(numberOf(left, span).divide(denominator, MathContext.DECIMAL128));
    }

    private BigDecimal numberOf(KValue value, SourceSpan span) {
        if (value instanceof KNumberValue numberValue) {
            return numberValue.value();
        }
        throw new RuntimeError("숫자 연산 대상이 아닙니다: " + value.typeName(), span);
    }

    private boolean equalsValue(KValue left, KValue right) {
        if (left instanceof KNumberValue ln && right instanceof KNumberValue rn) {
            return ln.value().compareTo(rn.value()) == 0;
        }
        if (left instanceof KStringValue ls && right instanceof KStringValue rs) {
            return Objects.equals(ls.value(), rs.value());
        }
        if (left instanceof KBooleanValue lb && right instanceof KBooleanValue rb) {
            return lb.value() == rb.value();
        }
        if (left instanceof KNullValue && right instanceof KNullValue) {
            return true;
        }
        return left == right;
    }

    private Iterable<KValue> toIterable(KValue value, SourceSpan span) {
        if (value instanceof KIterableValue iterableValue) {
            return iterableValue.iterable();
        }
        if (value instanceof KStringValue stringValue) {
            List<KValue> chars = new ArrayList<>();
            for (int i = 0; i < stringValue.value().length(); i++) {
                chars.add(new KStringValue(String.valueOf(stringValue.value().charAt(i))));
            }
            return chars;
        }
        throw new RuntimeError("반복 가능한 값이 아닙니다: " + value.typeName(), span);
    }

    private boolean isTruthy(KValue value) {
        if (value instanceof KBooleanValue b) {
            return b.value();
        }
        if (value instanceof KNullValue) {
            return false;
        }
        if (value instanceof KNumberValue n) {
            return n.value().compareTo(BigDecimal.ZERO) != 0;
        }
        if (value instanceof KStringValue s) {
            return !s.value().isEmpty();
        }
        return true;
    }

    private KValue literalToValue(Ast.LiteralExpr literalExpr) {
        return switch (literalExpr.type()) {
            case NUMBER -> new KNumberValue(new BigDecimal((String) literalExpr.value()));
            case STRING -> new KStringValue((String) literalExpr.value());
            case BOOLEAN -> new KBooleanValue((Boolean) literalExpr.value());
            case NULL -> KNullValue.INSTANCE;
        };
    }
}
