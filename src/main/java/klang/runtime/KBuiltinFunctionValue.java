package klang.runtime;

import klang.error.SourceSpan;

import java.util.List;

public record KBuiltinFunctionValue(
        String name,
        BuiltinBody body
) implements CallableValue {
    @Override
    public KValue call(Interpreter interpreter, List<KValue> args, SourceSpan span) {
        return body.invoke(interpreter, args, span);
    }

    @Override
    public String toString() {
        return "<내장함수 " + name + ">";
    }

    @FunctionalInterface
    public interface BuiltinBody {
        KValue invoke(Interpreter interpreter, List<KValue> args, SourceSpan span);
    }
}
