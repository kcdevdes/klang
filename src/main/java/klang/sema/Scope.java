package klang.sema;

import java.util.HashMap;
import java.util.Map;

public final class Scope {
    private final Scope parent;
    private final Map<String, Symbol> symbols = new HashMap<>();

    public Scope(Scope parent) {
        this.parent = parent;
    }

    public Scope parent() {
        return parent;
    }

    public Symbol getLocal(String name) {
        return symbols.get(name);
    }

    public Symbol resolve(String name) {
        Symbol local = symbols.get(name);
        if (local != null) {
            return local;
        }
        return parent == null ? null : parent.resolve(name);
    }

    public void define(Symbol symbol) {
        symbols.put(symbol.name(), symbol);
    }
}
