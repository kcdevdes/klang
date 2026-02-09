package klang.runtime;

import klang.error.SourceSpan;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public final class BuiltinRegistry {
    private BuiltinRegistry() {
    }

    public static void install(Environment env, PrintStream out) {
        env.define("출력", new KBuiltinFunctionValue("출력", (interpreter, args, span) -> {
            String line = args.stream().map(interpreter::stringify).collect(Collectors.joining(" "));
            out.println(line);
            return KNullValue.INSTANCE;
        }), false);

        env.define("길이", new KBuiltinFunctionValue("길이", (interpreter, args, span) -> {
            if (args.size() != 1) {
                throw new RuntimeError("길이는 인자 1개가 필요합니다.", span);
            }
            KValue value = args.get(0);
            if (value instanceof KStringValue s) {
                return new KNumberValue(BigDecimal.valueOf(s.value().length()));
            }
            if (value instanceof KRangeIterableValue r) {
                return new KNumberValue(BigDecimal.valueOf(r.endExclusive()));
            }
            throw new RuntimeError("길이를 계산할 수 없는 타입입니다: " + value.typeName(), span);
        }), false);

        env.define("범위", new KBuiltinFunctionValue("범위", (interpreter, args, span) -> {
            if (args.size() != 1) {
                throw new RuntimeError("범위는 인자 1개가 필요합니다.", span);
            }
            KValue value = args.get(0);
            if (!(value instanceof KNumberValue numberValue)) {
                throw new RuntimeError("범위 인자는 숫자여야 합니다.", span);
            }
            int n = asInt(numberValue.value(), span);
            if (n < 0) {
                throw new RuntimeError("범위 인자는 0 이상이어야 합니다.", span);
            }
            return new KRangeIterableValue(n);
        }), false);
    }

    private static int asInt(BigDecimal value, SourceSpan span) {
        try {
            return value.intValueExact();
        } catch (ArithmeticException e) {
            throw new RuntimeError("정수 값이 필요합니다.", span);
        }
    }
}
