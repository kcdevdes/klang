package klang.runtime;

public final class KNullValue implements KValue {
    public static final KNullValue INSTANCE = new KNullValue();

    private KNullValue() {
    }

    @Override
    public String toString() {
        return "없음";
    }
}
