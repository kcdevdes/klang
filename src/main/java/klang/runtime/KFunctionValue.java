package klang.runtime;

import klang.ast.Ast;
import klang.error.SourceSpan;

import java.util.List;

public record KFunctionValue(
        String name,
        List<String> params,
        List<Ast.Stmt> body,
        Environment closure
) implements CallableValue {
    @Override
    public KValue call(Interpreter interpreter, List<KValue> args, SourceSpan span) {
        if (args.size() != params.size()) {
            throw new RuntimeError("인자 개수가 맞지 않습니다. 기대=" + params.size() + ", 실제=" + args.size(), span);
        }

        Environment local = new Environment(closure);
        for (int i = 0; i < params.size(); i++) {
            local.define(params.get(i), args.get(i), true);
        }

        try {
            interpreter.executeBlock(body, local);
        } catch (ReturnSignal signal) {
            return signal.value();
        }
        return KNullValue.INSTANCE;
    }

    @Override
    public String toString() {
        return "<함수 " + name + ">";
    }
}
