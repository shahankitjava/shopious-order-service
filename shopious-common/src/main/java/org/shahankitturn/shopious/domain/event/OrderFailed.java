package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published when an order processing fails during SAGA orchestration.
 *
 * This event triggers compensation logic (payment reversal, inventory release).
 */
public record OrderFailed(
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
        return OrderServiceConstants.TOPIC_ORDER_FAILED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

