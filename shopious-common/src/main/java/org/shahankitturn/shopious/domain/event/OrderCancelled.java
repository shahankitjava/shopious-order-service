package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published when an order is cancelled (by customer or system).
 *
 * This is a terminal event signifying the end of the order lifecycle.
 */
public record OrderCancelled(
    String orderId,
    String reason,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_ORDER_CANCELLED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

