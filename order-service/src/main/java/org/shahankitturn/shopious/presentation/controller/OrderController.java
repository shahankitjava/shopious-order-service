package org.shahankitturn.shopious.presentation.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.shahankitturn.shopious.application.dto.CreateOrderRequest;
import org.shahankitturn.shopious.application.dto.OrderResponse;
import org.shahankitturn.shopious.application.service.OrderApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for order operations.
 *
 * Endpoints:
 * - POST /api/v1/orders: Create a new order
 * - GET /api/v1/orders/{orderId}: Retrieve order by ID
 * - GET /api/v1/orders/customer/{customerId}: Retrieve orders by customer
 *
 * All endpoints delegate to OrderApplicationService for business logic.
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    /**
     * Creates a new order.
     *
     * @param request the order creation request
     * @return the created order response with 201 status
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        log.info("Received request to create order for customer: {}", request.customerId());

        OrderResponse response = orderApplicationService.createOrder(request);

        log.info("Order created successfully with ID: {}", response.orderId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param orderId the order ID
     * @return the order response
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String orderId) {
        log.info("Received request to get order: {}", orderId);

        OrderResponse response = orderApplicationService.getOrderById(orderId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all orders for a customer.
     *
     * @param customerId the customer ID
     * @return list of order responses
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(@PathVariable String customerId) {
        log.info("Received request to get orders for customer: {}", customerId);

        List<OrderResponse> orders = orderApplicationService.getOrdersByCustomerId(customerId);

        return ResponseEntity.ok(orders);
    }
}

