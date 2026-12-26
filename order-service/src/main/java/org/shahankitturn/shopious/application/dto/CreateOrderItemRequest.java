package org.shahankitturn.shopious.application.dto;

import java.math.BigDecimal;

/**
 * DTO for representing an order item in API requests.
 */
public record CreateOrderItemRequest(
    String productId,
    String productName,
    int quantity,
    BigDecimal unitPrice
) {
}

