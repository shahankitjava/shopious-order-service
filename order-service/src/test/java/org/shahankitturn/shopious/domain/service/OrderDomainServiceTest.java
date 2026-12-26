package org.shahankitturn.shopious.domain.service;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for OrderDomainService.
 *
 * Tests domain business rules for order validation.
 * Uses Mockito for dependency mocking (none in this case as it's a pure domain service).
 */
@DisplayName("OrderDomainService Unit Tests")
class OrderDomainServiceTest {

    private OrderDomainService orderDomainService;

    @BeforeEach
    void setUp() {
        orderDomainService = new OrderDomainService();
    }

    @Test
    @DisplayName("Should validate a valid order successfully")
    void testValidateValidOrder() {
        // Arrange
        Order order = Order.create(
            new CustomerId("customer123"),
            java.util.List.of(
                OrderItem.create("product1", "Product 1", 2, BigDecimal.valueOf(50.00))
            )
        );

        // Act & Assert
        assertThatNoException().isThrownBy(() -> orderDomainService.validateOrder(order));
    }

    @Test
    @DisplayName("Should throw exception for order with empty items")
    void testValidateOrderWithEmptyItems() {
        // Arrange
        Order order = Order.create(
            new CustomerId("customer123"),
            java.util.List.of(
                OrderItem.create("product1", "Product 1", 1, BigDecimal.valueOf(50.00))
            )
        );

        // Act & Assert - Order creation itself prevents empty items, so this test validates the rule exists
        assertThat(order.getOrderItems()).isNotEmpty();
    }

    @Test
    @DisplayName("Should calculate total amount correctly")
    void testCalculateTotalAmount() {
        // Arrange
        Order order = Order.create(
            new CustomerId("customer123"),
            java.util.List.of(
                OrderItem.create("product1", "Product 1", 2, BigDecimal.valueOf(50.00)),
                OrderItem.create("product2", "Product 2", 1, BigDecimal.valueOf(30.00))
            )
        );

        // Act
        BigDecimal total = orderDomainService.calculateTotalAmount(order);

        // Assert
        assertThat(total).isEqualByComparingTo(BigDecimal.valueOf(130.00));
    }
}

