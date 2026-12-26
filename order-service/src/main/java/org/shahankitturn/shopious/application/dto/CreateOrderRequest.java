package org.shahankitturn.shopious.application.dto;

import java.util.List;

/**
 * DTO for creating a new order via the REST API.
 */
public record CreateOrderRequest(
    String customerId,
    List<CreateOrderItemRequest> items
) {
}

