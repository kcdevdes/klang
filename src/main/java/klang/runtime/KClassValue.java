package klang.runtime;

import klang.error.SourceSpan;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record KClassValue(
        String name,
        Map<String, KValue> fieldDefaults,
        Map<String, KFunctionValue> methods
) implements CallableValue {
    @Override
    public KValue call(Interpreter interpreter, List<KValue> args, SourceSpan span) {
        if (!args.isEmpty()) {
            throw new RuntimeError("클래스 생성자는 인자를 받지 않습니다: " + name, span);
        }
        Map<String, KValue> fields = new HashMap<>(fieldDefaults);
        return new KInstanceValue(this, fields);
    }

    @Override
    public String toString() {
        return "<클래스 " + name + ">";
    }
}
