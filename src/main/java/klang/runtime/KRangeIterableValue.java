package klang.runtime;

import java.math.BigDecimal;
import java.util.Iterator;

public record KRangeIterableValue(int endExclusive) implements KIterableValue {
    @Override
    public Iterable<KValue> iterable() {
        return () -> new Iterator<>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < endExclusive;
            }

            @Override
            public KValue next() {
                return new KNumberValue(BigDecimal.valueOf(cursor++));
            }
        };
    }

    @Override
    public String toString() {
        return "<범위 0.." + (endExclusive - 1) + ">";
    }
}
