package org.shahankitturn.shopious.domain.entity;

import java.math.BigDecimal;
import java.util.Objects;
import org.shahankitturn.shopious.shared.exception.InvalidOrderException;

/**
 * Entity representing a single item in an order.
 *
 * - Part of Order aggregate, has no independent lifecycle
 * - Immutable (Java 24 record)
 * - Contains product information and quantity
 */
public record OrderItem(
    String productId,
    String productName,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice
) {

    public OrderItem {
        Objects.requireNonNull(productId, "Product ID cannot be null");
        Objects.requireNonNull(productName, "Product name cannot be null");
        Objects.requireNonNull(unitPrice, "Unit price cannot be null");
        Objects.requireNonNull(totalPrice, "Total price cannot be null");

        if (productId.isBlank()) {
            throw new InvalidOrderException("Product ID cannot be blank");
        }

        if (productName.isBlank()) {
            throw new InvalidOrderException("Product name cannot be blank");
        }

        if (quantity <= 0) {
            throw new InvalidOrderException("Quantity must be greater than 0");
        }

        if (unitPrice.signum() <= 0) {
            throw new InvalidOrderException("Unit price must be greater than 0");
        }

        if (totalPrice.signum() <= 0) {
            throw new InvalidOrderException("Total price must be greater than 0");
        }

        // Verify total price matches quantity * unit price (allowing for rounding)
        BigDecimal expectedTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        if (totalPrice.abs().subtract(expectedTotal.abs()).abs().compareTo(BigDecimal.valueOf(0.01)) > 0) {
            throw new InvalidOrderException(
                String.format("Total price (%.2f) does not match quantity (%d) * unit price (%.2f = %.2f)",
                    totalPrice, quantity, unitPrice, expectedTotal)
            );
        }
    }

    /**
     * Factory method for creating an OrderItem.
     */
    public static OrderItem create(String productId, String productName, int quantity, BigDecimal unitPrice) {
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return new OrderItem(productId, productName, quantity, unitPrice, totalPrice);
    }
}

