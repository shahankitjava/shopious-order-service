package org.shahankitturn.shopious.application.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.shahankitturn.shopious.application.dto.CreateOrderItemRequest;
import org.shahankitturn.shopious.application.dto.CreateOrderRequest;
import org.shahankitturn.shopious.application.dto.OrderResponse;
import org.shahankitturn.shopious.application.port.OrderEventPublisher;
import org.shahankitturn.shopious.domain.service.OrderDomainService;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.event.OrderCreated;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.shared.exception.OrderNotFoundException;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderApplicationService Unit Tests (no containers)")
class OrderServiceIntegrationTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderDomainService orderDomainService;

    @Mock
    private OrderEventPublisher eventPublisher;

    @InjectMocks
    private OrderApplicationService orderApplicationService;

    @Captor
    ArgumentCaptor<OrderCreated> eventCaptor;

    @Test
    @DisplayName("Should create order, validate, persist and publish event")
    void testCreateOrderAndPublishEvent() {
        // Arrange
        CreateOrderRequest request = new CreateOrderRequest(
                "customer-unit-test",
                List.of(
                        new CreateOrderItemRequest("product1", "Unit Test Product", 2, BigDecimal.valueOf(49.99))
                )
        );

        // Act
        OrderResponse response = orderApplicationService.createOrder(request);

        // Assert - response
        assertThat(response).isNotNull();
        assertThat(response.orderId()).isNotEmpty();
        assertThat(response.status()).isEqualTo("PENDING");

        // Verify repository save and domain validation called
        verify(orderDomainService).validateOrder(org.mockito.ArgumentMatchers.any());
        verify(orderRepository).save(org.mockito.ArgumentMatchers.any());

        // Verify event published
        verify(eventPublisher).publish(eventCaptor.capture());
        OrderCreated published = eventCaptor.getValue();
        assertThat(published.customerId()).isEqualTo("customer-unit-test");
        assertThat(published.totalAmount()).isEqualByComparingTo(BigDecimal.valueOf(99.98));
    }

    @Test
    @DisplayName("Should calculate totals correctly for multiple items")
    void testCreateOrderWithMultipleItems() {
        // Arrange
        CreateOrderRequest request = new CreateOrderRequest(
                "customer-multi-items",
                List.of(
                        new CreateOrderItemRequest("product1", "Product 1", 2, BigDecimal.valueOf(30.00)),
                        new CreateOrderItemRequest("product2", "Product 2", 3, BigDecimal.valueOf(20.00)),
                        new CreateOrderItemRequest("product3", "Product 3", 1, BigDecimal.valueOf(50.00))
                )
        );

        // Act
        OrderResponse response = orderApplicationService.createOrder(request);

        // Assert
        assertThat(response.items()).hasSize(3);
        assertThat(response.totalAmount()).isEqualByComparingTo(BigDecimal.valueOf(170.00));
    }

    @Test
    @DisplayName("getOrderById should return mapped OrderResponse when order exists")
    void testGetOrderByIdFound() {
        // Arrange - build an Order aggregate and stub repository
        OrderItem item = OrderItem.create("p1", "Prod", 1, BigDecimal.valueOf(10.00));
        Order order = Order.create(new CustomerId("cust-123"), List.of(item));
        org.mockito.Mockito.when(orderRepository.findById(org.mockito.ArgumentMatchers.any(OrderId.class)))
            .thenReturn(java.util.Optional.of(order));

        // Act
        var response = orderApplicationService.getOrderById(order.orderId().value());

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.orderId()).isEqualTo(order.orderId().value());
        assertThat(response.customerId()).isEqualTo("cust-123");
    }

    @Test
    @DisplayName("getOrderById should throw OrderNotFoundException when missing")
    void testGetOrderByIdNotFound() {
        // Arrange
        org.mockito.Mockito.when(orderRepository.findById(org.mockito.ArgumentMatchers.any(OrderId.class)))
            .thenReturn(java.util.Optional.empty());

        // Act / Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
            orderApplicationService.getOrderById("non-existent-id")
        ).isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    @DisplayName("getOrdersByCustomerId should return list of orders mapped to responses")
    void testGetOrdersByCustomerIdReturnsList() {
        // Arrange
        OrderItem item = OrderItem.create("p1", "Prod", 2, BigDecimal.valueOf(5.00));
        Order o1 = Order.create(new CustomerId("cust-A"), List.of(item));
        Order o2 = Order.create(new CustomerId("cust-A"), List.of(item));
        org.mockito.Mockito.when(orderRepository.findByCustomerId(org.mockito.ArgumentMatchers.any()))
            .thenReturn(List.of(o1, o2));

        // Act
        var responses = orderApplicationService.getOrdersByCustomerId("cust-A");

        // Assert
        assertThat(responses).hasSize(2);
        assertThat(responses).allMatch(r -> r.customerId().equals("cust-A"));
    }
}

