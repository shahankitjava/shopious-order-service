package org.shahankitturn.shopious.domain.valueobject;

import java.math.BigDecimal;
import java.util.Objects;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;
import org.shahankitturn.shopious.shared.exception.InvalidOrderException;

/**
 * Value Object representing a monetary amount.
 *
 * - Immutable (Java 24 record)
 * - Encapsulates currency and amount
 * - Ensures amount is valid (positive, not null, within bounds)
 */
public record Amount(BigDecimal value, String currency) {

    public static final String DEFAULT_CURRENCY = "USD";

    public Amount {
        Objects.requireNonNull(value, "Amount value cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");

        if (currency.isBlank()) {
            throw new InvalidOrderException("Currency cannot be blank");
        }

        if (value.signum() < 0) {
            throw new InvalidOrderException("Amount cannot be negative");
        }

        if (value.compareTo(OrderServiceConstants.MIN_ORDER_AMOUNT) < 0) {
            throw new InvalidOrderException(
                String.format("Amount must be at least %.2f",
                    OrderServiceConstants.MIN_ORDER_AMOUNT)
            );
        }

        if (value.compareTo(OrderServiceConstants.MAX_ORDER_AMOUNT) > 0) {
            throw new InvalidOrderException(
                String.format("Amount cannot exceed %.2f",
                    OrderServiceConstants.MAX_ORDER_AMOUNT)
            );
        }
    }

    /**
     * Factory method for creating an Amount with default currency (USD).
     */
    public static Amount of(BigDecimal value) {
        return new Amount(value, DEFAULT_CURRENCY);
    }

    /**
     * Factory method for creating an Amount from a double value.
     */
    public static Amount of(double value, String currency) {
        return new Amount(BigDecimal.valueOf(value), currency);
    }

    @Override
    public String toString() {
        return String.format("%s %s", currency, value);
    }
}

