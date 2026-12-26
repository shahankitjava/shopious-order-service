package org.shahankitturn.shopious.domain.event;

import java.time.Instant;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published when payment authorization is requested from the Payment Service.
 */
public record PaymentShouldBeAuthorized(
    String orderId,
    String customerId,
    java.math.BigDecimal amount,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_PAYMENT_AUTHORIZATION_REQUESTED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

