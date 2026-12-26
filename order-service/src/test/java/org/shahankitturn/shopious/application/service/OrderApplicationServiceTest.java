package org.shahankitturn.shopious.application.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.shahankitturn.shopious.application.dto.CreateOrderItemRequest;
import org.shahankitturn.shopious.application.dto.CreateOrderRequest;
import org.shahankitturn.shopious.application.dto.OrderResponse;
import org.shahankitturn.shopious.application.port.OrderEventPublisher;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.service.OrderDomainService;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;
import org.shahankitturn.shopious.shared.exception.OrderNotFoundException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderApplicationService.
 *
 * Tests application logic using Mockito to mock repository and event publisher.
 * Verifies order creation workflow and event publishing.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderApplicationService Unit Tests")
class OrderApplicationServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderDomainService orderDomainService;

    @Mock
    private OrderEventPublisher eventPublisher;

    @InjectMocks
    private OrderApplicationService orderApplicationService;

    @BeforeEach
    void setUp() {
        // No additional setup needed as InjectMocks handles dependency injection
    }

    @Test
    @DisplayName("Should create order and publish event successfully")
    void testCreateOrderSuccess() {
        // Arrange
        CreateOrderRequest request = new CreateOrderRequest(
            "customer123",
            List.of(
                new CreateOrderItemRequest("product1", "Product 1", 2, BigDecimal.valueOf(50.00))
            )
        );

        // Mock the repository save (doesn't need to return anything for void method)
        doNothing().when(orderRepository).save(any(Order.class));

        // Mock domain service validation
        doNothing().when(orderDomainService).validateOrder(any(Order.class));

        // Mock event publisher
        doNothing().when(eventPublisher).publish(any());

        // Act
        OrderResponse response = orderApplicationService.createOrder(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.orderId()).isNotEmpty();
        assertThat(response.customerId()).isEqualTo("customer123");
        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.items()).hasSize(1);

        // Verify interactions
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderDomainService, times(1)).validateOrder(any(Order.class));
        verify(eventPublisher, times(1)).publish(any());
    }

    @Test
    @DisplayName("Should throw exception when order not found")
    void testGetOrderByIdNotFound() {
        // Arrange
        String orderId = UUID.randomUUID().toString();
        when(orderRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> orderApplicationService.getOrderById(orderId))
            .isInstanceOf(OrderNotFoundException.class)
            .hasMessageContaining("Order not found");
    }

    @Test
    @DisplayName("Should retrieve customer orders successfully")
    void testGetOrdersByCustomerSuccess() {
        // Arrange
        String customerId = "customer123";

        // Create test orders
        Order order1 = Order.create(
            new CustomerId(customerId),
            List.of(
                OrderItem.create(
                    "product1", "Product 1", 1, BigDecimal.valueOf(100.00)
                )
            )
        );

        when(orderRepository.findByCustomerId(any())).thenReturn(List.of(order1));

        // Act
        List<OrderResponse> responses = orderApplicationService.getOrdersByCustomerId(customerId);

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).customerId()).isEqualTo(customerId);

        // Verify repository was called
        verify(orderRepository, times(1)).findByCustomerId(any());
    }
}

