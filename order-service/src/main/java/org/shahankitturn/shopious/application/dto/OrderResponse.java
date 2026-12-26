package org.shahankitturn.shopious.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.shahankitturn.shopious.domain.aggregate.Order;

/**
 * DTO for order response in the REST API.
 */
public record OrderResponse(
    String orderId,
    String customerId,
    List<OrderItemResponse> items,
    BigDecimal totalAmount,
    String status,
    Instant createdAt,
    Instant updatedAt
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.orderId().value(),
            order.customerId().value(),
            order.getOrderItems().stream()
                .map(OrderItemResponse::from)
                .toList(),
            order.totalAmount(),
            order.status().toString(),
            order.createdAt(),
            order.updatedAt()
        );
    }
}

