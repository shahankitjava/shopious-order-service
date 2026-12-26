package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published when an order is successfully confirmed (payment + inventory both authorized).
 */
public record OrderConfirmed(
    String orderId,
    String paymentReference,
    String reservationReference,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_ORDER_CONFIRMED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

