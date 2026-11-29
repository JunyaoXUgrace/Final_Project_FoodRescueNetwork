package foodrescue.model.domain;

import java.math.BigDecimal;

/** Common input checks used by the model and its request records. */
public final class ModelValues {
    private ModelValues() {
    }

    public static String text(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.strip();
    }

    public static BigDecimal positiveLbs(BigDecimal pounds) {
        if (pounds == null || pounds.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero pounds");
        }
        return pounds;
    }
}
