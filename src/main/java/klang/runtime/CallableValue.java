package klang.runtime;

import klang.error.SourceSpan;

import java.util.List;

public sealed interface CallableValue extends KValue permits
        KFunctionValue,
        KBuiltinFunctionValue,
        KClassValue,
        KBoundMethodValue {
    KValue call(Interpreter interpreter, List<KValue> args, SourceSpan span);
}
