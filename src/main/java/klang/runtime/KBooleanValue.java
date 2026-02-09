package klang.runtime;

public record KBooleanValue(boolean value) implements KValue {
    @Override
    public String toString() {
        return value ? "참" : "거짓";
    }
}
