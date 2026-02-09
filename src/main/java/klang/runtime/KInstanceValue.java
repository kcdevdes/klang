package klang.runtime;

import java.util.Map;

public record KInstanceValue(
        KClassValue klass,
        Map<String, KValue> fields
) implements KValue {
    @Override
    public String toString() {
        return "<" + klass.name() + " 인스턴스>";
    }
}
