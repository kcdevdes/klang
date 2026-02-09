package klang.runtime;

import klang.error.SourceSpan;

import java.util.ArrayList;
import java.util.List;

public record KBoundMethodValue(KInstanceValue self, KFunctionValue function) implements CallableValue {
    @Override
    public KValue call(Interpreter interpreter, List<KValue> args, SourceSpan span) {
        List<KValue> withSelf = new ArrayList<>(args.size() + 1);
        withSelf.add(self);
        withSelf.addAll(args);
        return function.call(interpreter, withSelf, span);
    }

    @Override
    public String toString() {
        return "<바인드메서드 " + function.name() + ">";
    }
}
