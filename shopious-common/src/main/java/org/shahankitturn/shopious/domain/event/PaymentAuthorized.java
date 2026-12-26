package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published by Payment Service when payment authorization is successful.
 */
public record PaymentAuthorized(
    String orderId,
    String paymentReference,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_PAYMENT_AUTHORIZED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

