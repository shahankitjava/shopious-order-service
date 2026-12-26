package org.shahankitturn.shopious.application.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.shahankitturn.shopious.application.dto.CreateOrderRequest;
import org.shahankitturn.shopious.application.dto.OrderResponse;
import org.shahankitturn.shopious.application.port.OrderEventPublisher;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.entity.OrderItem;
import org.shahankitturn.shopious.domain.event.OrderCreated;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.service.OrderDomainService;
import org.shahankitturn.shopious.domain.valueobject.CustomerId;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.shahankitturn.shopious.shared.exception.OrderNotFoundException;
import org.springframework.stereotype.Service;
import java.time.Instant;

/**
 * Application Service for managing orders.
 *
 * Orchestrates domain logic, repository access, and event publishing.
 * Follows the CQRS pattern separating commands (create order) from queries (get order).
 *
 * - Handles transactional boundaries
 * - Converts between DTOs and domain models
 * - Calls domain services for business logic
 * - Publishes domain events
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderApplicationService {

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;
    private final OrderEventPublisher eventPublisher;

    /**
     * Creates a new order and initiates SAGA orchestration.
     *
     * @param request the order creation request
     * @return the created order response
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        // Convert request to domain model
        List<OrderItem> items = request.items().stream()
            .map(itemRequest -> OrderItem.create(
                itemRequest.productId(),
                itemRequest.productName(),
                itemRequest.quantity(),
                itemRequest.unitPrice()
            ))
            .toList();

        // Create order aggregate
        Order order = Order.create(
            new CustomerId(request.customerId()),
            items
        );

        // Validate order using domain service
        orderDomainService.validateOrder(order);

        // Persist order
        orderRepository.save(order);

        // Publish OrderCreated event to trigger SAGA orchestration
        OrderCreated event = new OrderCreated(
            order.orderId().value(),
            order.customerId().value(),
            order.getOrderItems(),
            order.totalAmount(),
            Instant.now()
        );
        eventPublisher.publish(event);

        // Return response
        return OrderResponse.from(order);
    }

    /**
     * Retrieves an order by ID.
     *
     * @param orderId the order ID
     * @return the order response
     * @throws OrderNotFoundException if order not found
     */
    public OrderResponse getOrderById(String orderId) {
        Order order = orderRepository.findById(new OrderId(orderId))
            .orElseThrow(() -> new OrderNotFoundException(
                "Order not found with ID: " + orderId
            ));
        return OrderResponse.from(order);
    }

    /**
     * Retrieves all orders for a customer.
     *
     * @param customerId the customer ID
     * @return list of order responses
     */
    public List<OrderResponse> getOrdersByCustomerId(String customerId) {
        List<Order> orders = orderRepository.findByCustomerId(new CustomerId(customerId));
        return orders.stream()
            .map(OrderResponse::from)
            .toList();
    }
}

