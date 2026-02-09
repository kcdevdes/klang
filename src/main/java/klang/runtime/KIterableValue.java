package klang.runtime;

public sealed interface KIterableValue extends KValue permits KRangeIterableValue {
    Iterable<KValue> iterable();
}
