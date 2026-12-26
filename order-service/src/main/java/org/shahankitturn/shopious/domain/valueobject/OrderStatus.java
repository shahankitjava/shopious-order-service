package org.shahankitturn.shopious.domain.valueobject;

/**
 * Value Object representing the Order Status.
 *
 * Defines all possible states an order can have during its lifecycle.
 *
 * State transitions:
 * PENDING → PAYMENT_PROCESSING → INVENTORY_RESERVATION → CONFIRMED
 * PENDING → FAILED (at any stage)
 * CONFIRMED → CANCELLED
 */
public enum OrderStatus {
    PENDING("Pending - Order created, awaiting payment processing"),
    PAYMENT_PROCESSING("Payment processing - Authorization in progress"),
    PAYMENT_FAILED("Payment failed - Order cancellation initiated"),
    INVENTORY_RESERVATION("Inventory reservation - Stock check in progress"),
    INVENTORY_REJECTED("Inventory rejected - Items unavailable, order cancellation initiated"),
    CONFIRMED("Confirmed - Payment and inventory verified, order ready for fulfillment"),
    FAILED("Failed - SAGA execution failed, order cancelled"),
    CANCELLED("Cancelled - Order cancelled by customer or system");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Determines if this status is a terminal state (no further transitions possible).
     */
    public boolean isTerminal() {
        return this == CONFIRMED || this == FAILED || this == CANCELLED;
    }

    /**
     * Determines if this status indicates a failure.
     */
    public boolean isFailure() {
        return this == FAILED || this == PAYMENT_FAILED || this == INVENTORY_REJECTED;
    }
}

