package org.shahankitturn.shopious.domain.valueobject;

import java.util.Objects;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;
import org.shahankitturn.shopious.shared.exception.InvalidOrderException;

/**
 * Value Object representing a Customer Identifier.
 *
 * - Immutable (Java 24 record)
 * - Encapsulates customer identification logic
 * - Validates customer ID constraints
 */
public record CustomerId(String value) {

    public CustomerId {
        Objects.requireNonNull(value, "CustomerId value cannot be null");
        if (value.isBlank()) {
            throw new InvalidOrderException("CustomerId cannot be blank");
        }
        if (value.length() < OrderServiceConstants.MIN_CUSTOMER_ID_LENGTH ||
            value.length() > OrderServiceConstants.MAX_CUSTOMER_ID_LENGTH) {
            throw new InvalidOrderException(
                String.format("CustomerId length must be between %d and %d",
                    OrderServiceConstants.MIN_CUSTOMER_ID_LENGTH,
                    OrderServiceConstants.MAX_CUSTOMER_ID_LENGTH)
            );
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

