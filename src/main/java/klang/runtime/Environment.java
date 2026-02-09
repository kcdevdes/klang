package klang.runtime;

import klang.error.SourceSpan;

import java.util.HashMap;
import java.util.Map;

public final class Environment {
    private final Environment parent;
    private final Map<String, Binding> values = new HashMap<>();

    public Environment(Environment parent) {
        this.parent = parent;
    }

    public Environment parent() {
        return parent;
    }

    public boolean hasLocal(String name) {
        return values.containsKey(name);
    }

    public void define(String name, KValue value, boolean mutable) {
        values.put(name, new Binding(value, mutable));
    }

    public void setLocal(String name, KValue value, SourceSpan span) {
        Binding current = values.get(name);
        if (current == null) {
            values.put(name, new Binding(value, true));
            return;
        }
        if (!current.mutable) {
            throw new RuntimeError("상수는 재할당할 수 없습니다: " + name, span);
        }
        values.put(name, new Binding(value, true));
    }

    public KValue get(String name, SourceSpan span) {
        Binding local = values.get(name);
        if (local != null) {
            return local.value;
        }
        if (parent != null) {
            return parent.get(name, span);
        }
        throw new RuntimeError("미정의 식별자: " + name, span);
    }

    public KValue getOrNull(String name) {
        Binding local = values.get(name);
        if (local != null) {
            return local.value;
        }
        return parent == null ? null : parent.getOrNull(name);
    }

    public Map<String, KValue> snapshotValues() {
        Map<String, KValue> snapshot = new HashMap<>();
        for (Map.Entry<String, Binding> entry : values.entrySet()) {
            snapshot.put(entry.getKey(), entry.getValue().value);
        }
        return snapshot;
    }

    private record Binding(KValue value, boolean mutable) {
    }
}
