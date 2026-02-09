package klang.runtime;

public sealed interface KValue permits
        KNumberValue,
        KStringValue,
        KBooleanValue,
        KNullValue,
        KInstanceValue,
        CallableValue,
        KIterableValue {
    default String typeName() {
        return getClass().getSimpleName();
    }
}
