package org.shahankitturn.shopious.application.dto;

import java.math.BigDecimal;

import org.shahankitturn.shopious.domain.entity.OrderItem;

/**
 * DTO for order item response in the REST API.
 */
public record OrderItemResponse(
    String productId,
    String productName,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice
) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
            item.productId(),
            item.productName(),
            item.quantity(),
            item.unitPrice(),
            item.totalPrice()
        );
    }
}

