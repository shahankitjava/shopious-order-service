package org.shahankitturn.shopious.domain.aggregate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.domain.valueobject.OrderStatus;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;
import org.shahankitturn.shopious.shared.exception.InvalidOrderException;

/**
 * Aggregate Root representing an Order.
 *
 * Domain-Driven Design: An Order is the aggregate root that contains OrderItem entities.
 * All access to order data goes through this aggregate.
 *
 * Immutable design: Use records for all fields, enforce validation in the constructor.
 */
public record Order(
    OrderId orderId,
    CustomerId customerId,
    List<OrderItem> items,
    BigDecimal totalAmount,
    Instant createdAt,
    Instant updatedAt,
    OrderStatus status,
    String paymentReference,
    String reservationReference
) {

    public Order {
        Objects.requireNonNull(orderId, "OrderId cannot be null");
        Objects.requireNonNull(customerId, "CustomerId cannot be null");
        Objects.requireNonNull(items, "Items cannot be null");
        Objects.requireNonNull(totalAmount, "Total amount cannot be null");
        Objects.requireNonNull(createdAt, "CreatedAt cannot be null");
        Objects.requireNonNull(status, "Status cannot be null");

        // Validate items
        if (items.isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }

        if (items.size() > OrderServiceConstants.MAX_ORDER_ITEMS) {
            throw new InvalidOrderException(
                "Order cannot have more than " + OrderServiceConstants.MAX_ORDER_ITEMS + " items"
            );
        }

        // Validate total amount
        if (totalAmount.signum() <= 0) {
            throw new InvalidOrderException("Total amount must be greater than 0");
        }

        if (totalAmount.compareTo(OrderServiceConstants.MIN_ORDER_AMOUNT) < 0) {
            throw new InvalidOrderException(
                "Order total must be at least " + OrderServiceConstants.MIN_ORDER_AMOUNT
            );
        }

        if (totalAmount.compareTo(OrderServiceConstants.MAX_ORDER_AMOUNT) > 0) {
            throw new InvalidOrderException(
                "Order total cannot exceed " + OrderServiceConstants.MAX_ORDER_AMOUNT
            );
        }

        // Return unmodifiable copy of items
        items = List.copyOf(items);
    }

    /**
     * Creates a new Order with PENDING status.
     *
     * @param customerId the customer placing the order
     * @param items the order items
     * @return a new Order instance
     */
    public static Order create(CustomerId customerId, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }

        BigDecimal totalAmount = items.stream()
            .map(OrderItem::totalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Order(
            new OrderId(java.util.UUID.randomUUID().toString()),
            customerId,
            items,
            totalAmount,
            Instant.now(),
            Instant.now(),
            OrderStatus.PENDING,
            null,
            null
        );
    }

    /**
     * Returns an unmodifiable copy of the order items.
     */
    public List<OrderItem> getOrderItems() {
        return List.copyOf(items);
    }

    /**
     * Creates a copy of this order with updated status.
     */
    public Order withStatus(OrderStatus newStatus) {
        return new Order(
            orderId,
            customerId,
            items,
            totalAmount,
            createdAt,
            Instant.now(),
            newStatus,
            paymentReference,
            reservationReference
        );
    }

    /**
     * Creates a copy of this order with payment reference.
     */
    public Order withPaymentReference(String reference) {
        return new Order(
            orderId,
            customerId,
            items,
            totalAmount,
            createdAt,
            Instant.now(),
            status,
            reference,
            reservationReference
        );
    }

    /**
     * Creates a copy of this order with reservation reference.
     */
    public Order withReservationReference(String reference) {
        return new Order(
            orderId,
            customerId,
            items,
            totalAmount,
            createdAt,
            Instant.now(),
            status,
            paymentReference,
            reference
        );
    }

    /**
     * Determines if this order is in a processing state.
     */
    public boolean isProcessing() {
        return status == OrderStatus.PAYMENT_PROCESSING || status == OrderStatus.INVENTORY_RESERVATION;
    }

    /**
     * Determines if this order has reached a terminal state.
     */
    public boolean isTerminal() {
        return status.isTerminal();
    }
}

