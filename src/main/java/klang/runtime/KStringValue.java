package klang.runtime;

public record KStringValue(String value) implements KValue {
    @Override
    public String toString() {
        return value;
    }
}
