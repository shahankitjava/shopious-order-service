package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published by Inventory Service when inventory reservation is successful.
 */
public record InventoryReserved(
    String orderId,
    String reservationReference,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_INVENTORY_RESERVED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

