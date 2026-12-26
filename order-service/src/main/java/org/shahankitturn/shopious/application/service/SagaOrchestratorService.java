package org.shahankitturn.shopious.application.service;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.application.port.OrderEventPublisher;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.event.*;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.domain.valueobject.OrderStatus;
import org.shahankitturn.shopious.shared.exception.SagaExecutionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SAGA Orchestrator Service for managing the order processing workflow.
 *
 * Implements the SAGA Pattern for distributed transactions across multiple services:
 * - Order Service (this service) - orchestrator
 * - Payment Service
 * - Inventory Service
 *
 * State transitions:
 * PENDING → PAYMENT_PROCESSING → INVENTORY_RESERVATION → CONFIRMED (success)
 * PENDING → PAYMENT_PROCESSING → PAYMENT_FAILED → FAILED (failure)
 * PENDING → PAYMENT_PROCESSING → INVENTORY_RESERVATION → INVENTORY_REJECTED → FAILED (failure)
 *
 * This service acts as an event handler for domain events from other services
 * and coordinates the SAGA steps.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SagaOrchestratorService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;

    /**
     * Handles OrderCreated event - initiates SAGA by requesting payment authorization.
     */
    public void handleOrderCreated(OrderCreated event) {
        log.info("Processing OrderCreated event for order: {}", event.getOrderId());

        Order order = orderRepository.findById(new OrderId(event.getOrderId()))
            .orElseThrow(() -> new SagaExecutionException(
                "Order not found: " + event.getOrderId()
            ));

        // Update order status to PAYMENT_PROCESSING
        Order updatedOrder = order.withStatus(OrderStatus.PAYMENT_PROCESSING);
        orderRepository.save(updatedOrder);

        // Publish PaymentShouldBeAuthorized event
        PaymentShouldBeAuthorized paymentEvent = new PaymentShouldBeAuthorized(
            event.getOrderId(),
            event.customerId(),
            event.totalAmount(),
            Instant.now()
        );
        eventPublisher.publish(paymentEvent);

        log.info("Published PaymentShouldBeAuthorized event for order: {}", event.getOrderId());
    }

    /**
     * Handles PaymentAuthorized event - moves to inventory reservation step.
     */
    public void handlePaymentAuthorized(PaymentAuthorized event) {
        log.info("Processing PaymentAuthorized event for order: {}", event.getOrderId());

        Order order = orderRepository.findById(new OrderId(event.getOrderId()))
            .orElseThrow(() -> new SagaExecutionException(
                "Order not found: " + event.getOrderId()
            ));

        // Verify order is in expected state
        if (order.status() != OrderStatus.PAYMENT_PROCESSING) {
            throw new SagaExecutionException(
                "Order is in unexpected state: " + order.status() +
                ". Expected: PAYMENT_PROCESSING"
            );
        }

        // Update order with payment reference and move to INVENTORY_RESERVATION
        Order updatedOrder = order
            .withPaymentReference(event.paymentReference())
            .withStatus(OrderStatus.INVENTORY_RESERVATION);
        orderRepository.save(updatedOrder);

        // Publish InventoryShouldBeReserved event
        InventoryShouldBeReserved inventoryEvent = new InventoryShouldBeReserved(
            event.getOrderId(),
            order.getOrderItems(),
            Instant.now()
        );
        eventPublisher.publish(inventoryEvent);

        log.info("Published InventoryShouldBeReserved event for order: {}", event.getOrderId());
    }

    /**
     * Handles PaymentFailed event - triggers SAGA failure and compensation.
     */
    public void handlePaymentFailed(PaymentFailed event) {
        log.warn("Processing PaymentFailed event for order: {}", event.getOrderId());

        Order order = orderRepository.findById(new OrderId(event.getOrderId()))
            .orElseThrow(() -> new SagaExecutionException(
                "Order not found: " + event.getOrderId()
            ));

        // Update order status to FAILED
        Order failedOrder = order.withStatus(OrderStatus.FAILED);
        orderRepository.save(failedOrder);

        // Publish OrderFailed event
        OrderFailed failureEvent = new OrderFailed(
            event.getOrderId(),
            "Payment authorization failed: " + event.reason(),
            Instant.now()
        );
        eventPublisher.publish(failureEvent);

        log.warn("published OrderFailed event for order: {}", event.getOrderId());
    }

    /**
     * Handles InventoryReserved event - completes the SAGA successfully.
     */
    public void handleInventoryReserved(InventoryReserved event) {
        log.info("Processing InventoryReserved event for order: {}", event.getOrderId());

        Order order = orderRepository.findById(new OrderId(event.getOrderId()))
            .orElseThrow(() -> new SagaExecutionException(
                "Order not found: " + event.getOrderId()
            ));

        // Verify order is in expected state
        if (order.status() != OrderStatus.INVENTORY_RESERVATION) {
            throw new SagaExecutionException(
                "Order is in unexpected state: " + order.status() +
                ". Expected: INVENTORY_RESERVATION"
            );
        }

        // Update order with reservation reference and mark as CONFIRMED
        Order confirmedOrder = order
            .withReservationReference(event.reservationReference())
            .withStatus(OrderStatus.CONFIRMED);
        orderRepository.save(confirmedOrder);

        // Publish OrderConfirmed event
        OrderConfirmed confirmationEvent = new OrderConfirmed(
            event.getOrderId(),
            order.paymentReference(),
            event.reservationReference(),
            Instant.now()
        );
        eventPublisher.publish(confirmationEvent);

        log.info("Published OrderConfirmed event for order: {}", event.getOrderId());
    }

    /**
     * Handles InventoryRejected event - triggers SAGA failure and compensation.
     */
    public void handleInventoryRejected(InventoryRejected event) {
        log.warn("Processing InventoryRejected event for order: {}", event.getOrderId());

        Order order = orderRepository.findById(new OrderId(event.getOrderId()))
            .orElseThrow(() -> new SagaExecutionException(
                "Order not found: " + event.getOrderId()
            ));

        // Update order status to FAILED
        Order failedOrder = order.withStatus(OrderStatus.FAILED);
        orderRepository.save(failedOrder);

        // Publish OrderFailed event with compensation trigger
        OrderFailed failureEvent = new OrderFailed(
            event.getOrderId(),
            "Inventory reservation failed: " + event.reason(),
            Instant.now()
        );
        eventPublisher.publish(failureEvent);

        log.warn("Published OrderFailed event for order: {} (inventory rejection)", event.getOrderId());
    }
}

