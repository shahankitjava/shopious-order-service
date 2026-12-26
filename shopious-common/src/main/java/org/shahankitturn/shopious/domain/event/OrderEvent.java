package org.shahankitturn.shopious.domain.event;

import java.time.Instant;

/**
 * Base sealed interface for all Order domain events.
 *
 * Using Java 24 sealed classes restricts which classes can implement this interface,
 * providing type safety and enabling exhaustiveness checking in pattern matching.
 *
 * All domain events represent significant business occurrences that happened to an Order.
 * These events are published to the message bus and consumed by SAGA orchestrator and other services.
 */
public sealed interface OrderEvent
    permits OrderCreated, PaymentShouldBeAuthorized, PaymentAuthorized, PaymentFailed,
            InventoryShouldBeReserved, InventoryReserved, InventoryRejected,
            OrderConfirmed, OrderFailed, OrderCancelled {

    /**
     * Returns the order ID associated with this event.
     */
    String getOrderId();

    /**
     * Returns when this event occurred.
     */
    Instant getTimestamp();

    /**
     * Returns event type for routing and filtering.
     */
    String getEventType();
}

