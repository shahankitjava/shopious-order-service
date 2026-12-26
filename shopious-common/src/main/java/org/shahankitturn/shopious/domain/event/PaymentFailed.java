package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published by Payment Service when payment authorization fails.
 */
public record PaymentFailed(
    String orderId,
    String reason,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_PAYMENT_FAILED;
    }
}

