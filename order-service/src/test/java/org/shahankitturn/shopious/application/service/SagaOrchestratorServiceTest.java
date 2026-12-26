package org.shahankitturn.shopious.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.shahankitturn.shopious.application.port.OrderEventPublisher;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.event.*;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.domain.valueobject.OrderStatus;
import org.shahankitturn.shopious.shared.exception.SagaExecutionException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SagaOrchestratorService.
 * <p>
 * Tests SAGA orchestration state transitions and event handling using Mockito mocks.
 * Verifies that the orchestrator correctly transitions order states and publishes events.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SagaOrchestratorService Unit Tests")
class SagaOrchestratorServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher eventPublisher;

    @InjectMocks
    private SagaOrchestratorService sagaOrchestratorService;

    private Order testOrder;
    private OrderId testOrderId;

    @BeforeEach
    void setUp() {
        testOrderId = new OrderId("12345678-1234-1234-1234-123456789012");
        testOrder = Order.create(
                new CustomerId("customer123"),
                List.of(
                        OrderItem.create("product1", "Product 1", 2, BigDecimal.valueOf(50.00))
                )
        );
    }

    @Test
    @DisplayName("Should handle OrderCreated event and move to PAYMENT_PROCESSING state")
    void testHandleOrderCreatedEvent() {
        // Arrange
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

        OrderCreated event = new OrderCreated(
                testOrderId.value(),
                "customer123",
                testOrder.getOrderItems(),
                testOrder.totalAmount(),
                Instant.now()
        );

        // Act
        sagaOrchestratorService.handleOrderCreated(event);

        // Assert
        verify(orderRepository, times(1)).findById(testOrderId);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publish(any(PaymentShouldBeAuthorized.class));
    }

    @Test
    @DisplayName("Should handle PaymentAuthorized event and move to INVENTORY_RESERVATION state")
    void testHandlePaymentAuthorizedEvent() {
        // Arrange
        Order paymentProcessingOrder = testOrder.withStatus(OrderStatus.PAYMENT_PROCESSING);
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(paymentProcessingOrder));

        PaymentAuthorized event = new PaymentAuthorized(
                testOrderId.value(),
                "payment-ref-123",
                Instant.now()
        );

        // Act
        sagaOrchestratorService.handlePaymentAuthorized(event);

        // Assert
        verify(orderRepository, times(1)).findById(testOrderId);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publish(any(InventoryShouldBeReserved.class));
    }

    @Test
    @DisplayName("Should handle PaymentFailed event and move to FAILED state")
    void testHandlePaymentFailedEvent() {
        // Arrange
        Order paymentProcessingOrder = testOrder.withStatus(OrderStatus.PAYMENT_PROCESSING);
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(paymentProcessingOrder));

        PaymentFailed event = new PaymentFailed(
                testOrderId.value(),
                "Insufficient funds",
                Instant.now()
        );

        // Act
        sagaOrchestratorService.handlePaymentFailed(event);

        // Assert
        verify(orderRepository, times(1)).findById(testOrderId);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publish(any(OrderFailed.class));
    }

    @Test
    @DisplayName("Should handle InventoryReserved event and move to CONFIRMED state")
    void testHandleInventoryReservedEvent() {
        // Arrange
        Order inventoryReservationOrder = testOrder
                .withStatus(OrderStatus.INVENTORY_RESERVATION)
                .withPaymentReference("payment-ref-123");
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(inventoryReservationOrder));

        InventoryReserved event = new InventoryReserved(
                testOrderId.value(),
                "reservation-ref-456",
                Instant.now()
        );

        // Act
        sagaOrchestratorService.handleInventoryReserved(event);

        // Assert
        verify(orderRepository, times(1)).findById(testOrderId);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publish(any(OrderConfirmed.class));
    }

    @Test
    @DisplayName("Should handle InventoryRejected event and move to FAILED state")
    void testHandleInventoryRejectedEvent() {
        // Arrange
        Order inventoryReservationOrder = testOrder.withStatus(OrderStatus.INVENTORY_RESERVATION);
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(inventoryReservationOrder));

        InventoryRejected event = new InventoryRejected(
                testOrderId.value(),
                "Item out of stock",
                Instant.now()
        );

        // Act
        sagaOrchestratorService.handleInventoryRejected(event);

        // Assert
        verify(orderRepository, times(1)).findById(testOrderId);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publish(any(OrderFailed.class));
    }

    @Test
    @DisplayName("Should throw exception when order not found during payment authorization")
    void testHandlePaymentAuthorizedOrderNotFound() {
        // Arrange
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.empty());

        PaymentAuthorized event = new PaymentAuthorized(
                testOrderId.value(),
                "payment-ref-123",
                Instant.now()
        );

        // Act & Assert
        assertThatThrownBy(() -> sagaOrchestratorService.handlePaymentAuthorized(event))
                .isInstanceOf(SagaExecutionException.class)
                .hasMessageContaining("Order not found");
    }

    @Test
    @DisplayName("Should throw exception when order is in unexpected state")
    void testHandlePaymentAuthorizedUnexpectedState() {
        // Arrange - Order is in PENDING state, not PAYMENT_PROCESSING
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

        PaymentAuthorized event = new PaymentAuthorized(
                testOrderId.value(),
                "payment-ref-123",
                Instant.now()
        );

        // Act & Assert
        assertThatThrownBy(() -> sagaOrchestratorService.handlePaymentAuthorized(event))
                .isInstanceOf(SagaExecutionException.class)
                .hasMessageContaining("unexpected state");
    }
}

