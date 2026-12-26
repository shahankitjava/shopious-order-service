package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import java.util.List;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published when inventory reservation is requested from the Inventory Service.
 */
public record InventoryShouldBeReserved(
    String orderId,
    List<OrderItem> items,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_INVENTORY_RESERVE_REQUESTED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

