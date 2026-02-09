package klang.runtime;

import java.math.BigDecimal;

public record KNumberValue(BigDecimal value) implements KValue {
    @Override
    public String toString() {
        return value.stripTrailingZeros().toPlainString();
    }
}
