package klang.runtime;

public final class ReturnSignal extends RuntimeException {
    private final KValue value;

    public ReturnSignal(KValue value) {
        this.value = value;
    }

    public KValue value() {
        return value;
    }
}
