package org.shahankitturn.shopious.domain.valueobject;

import java.util.Objects;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;
import org.shahankitturn.shopious.shared.exception.InvalidOrderException;

/**
 * Value Object representing an Order Identifier.
 *
 * - Immutable (Java 24 record)
 * - No identity, only value matters
 * - Ensures order ID is always valid
 *
 * This follows Domain-Driven Design principles where OrderId encapsulates
 * the business concept of an order identifier.
 */
public record OrderId(String value) {

    public OrderId {
        Objects.requireNonNull(value, "OrderId value cannot be null");
        if (value.isBlank()) {
            throw new InvalidOrderException("OrderId cannot be blank");
        }
        if (value.length() != OrderServiceConstants.ORDER_ID_LENGTH) {
            throw new InvalidOrderException(
                String.format("OrderId must be exactly %d characters (UUID format)",
                    OrderServiceConstants.ORDER_ID_LENGTH)
            );
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

