package org.shahankitturn.shopious.domain.service;

import java.math.BigDecimal;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;
import org.shahankitturn.shopious.shared.exception.InvalidOrderException;
import org.springframework.stereotype.Component;

/**
 * Domain Service for Order validation logic.
 *
 * Contains business rules that don't fit into a single entity.
 * Stateless and expresses business logic.
 *
 * Following DDD: Domain Services are used for logic involving multiple aggregates
 * or for business rules that are global to the bounded context.
 */
@Component
public class OrderDomainService {

    /**
     * Validates that the order meets all business requirements.
     *
     * @param order the order to validate
     * @throws InvalidOrderException if any validation fails
     */
    public void validateOrder(Order order) {
        validateOrderItems(order);
        validateOrderAmount(order);
    }

    /**
     * Validates that the order contains at least the minimum number of items.
     */
    private void validateOrderItems(Order order) {
        if (order.getOrderItems().isEmpty()) {
            throw new InvalidOrderException("Order must contain at least " +
                OrderServiceConstants.MIN_ORDER_ITEMS + " item(s)");
        }

        if (order.getOrderItems().size() > OrderServiceConstants.MAX_ORDER_ITEMS) {
            throw new InvalidOrderException("Order cannot contain more than " +
                OrderServiceConstants.MAX_ORDER_ITEMS + " items");
        }
    }

    /**
     * Validates that the order amount is within the allowed range.
     */
    private void validateOrderAmount(Order order) {
        BigDecimal totalAmount = order.totalAmount();

        if (totalAmount.compareTo(OrderServiceConstants.MIN_ORDER_AMOUNT) < 0) {
            throw new InvalidOrderException(
                String.format("Order total (%.2f) must be at least %.2f",
                    totalAmount, OrderServiceConstants.MIN_ORDER_AMOUNT)
            );
        }

        if (totalAmount.compareTo(OrderServiceConstants.MAX_ORDER_AMOUNT) > 0) {
            throw new InvalidOrderException(
                String.format("Order total (%.2f) cannot exceed %.2f",
                    totalAmount, OrderServiceConstants.MAX_ORDER_AMOUNT)
            );
        }
    }

    /**
     * Calculates the total amount from order items.
     *
     * @param order the order
     * @return the total amount
     */
    public BigDecimal calculateTotalAmount(Order order) {
        return order.getOrderItems().stream()
            .map(item -> item.totalPrice())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

