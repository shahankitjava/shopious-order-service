package org.shahankitturn.shopious.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Event published when a new order is created.
 *
 * This is the first event in the order lifecycle and triggers the SAGA orchestration.
 */
public record OrderCreated(
    String orderId,
    String customerId,
    List<OrderItem> items,
    BigDecimal totalAmount,
    Instant timestamp
) implements OrderEvent {

    @Override
    public String getOrderId() {
        return orderId;
    }

    @Override
    public String getEventType() {
        return OrderServiceConstants.TOPIC_ORDER_CREATED;
    }

    @Override
    public Instant getTimestamp() {
        return Instant.now();
    }
}

