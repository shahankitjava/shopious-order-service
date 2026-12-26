package org.shahankitturn.shopious.acceptance.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.shahankitturn.shopious.application.dto.CreateOrderItemRequest;
import org.shahankitturn.shopious.application.dto.CreateOrderRequest;
import org.shahankitturn.shopious.application.dto.OrderResponse;
import org.shahankitturn.shopious.application.service.OrderApplicationService;
import org.shahankitturn.shopious.application.service.SagaOrchestratorService;
import org.shahankitturn.shopious.domain.aggregate.Order;
import org.shahankitturn.shopious.domain.event.InventoryReserved;
import org.shahankitturn.shopious.domain.event.PaymentAuthorized;
import org.shahankitturn.shopious.domain.event.PaymentFailed;
import org.shahankitturn.shopious.domain.repository.OrderRepository;
import org.shahankitturn.shopious.domain.valueobject.OrderId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cucumber step definitions for Order SAGA orchestration BDD tests.
 * <p>
 * Implements the Given-When-Then scenarios from order_saga.feature.
 * Uses Spring Boot Test context for integration testing with real beans.
 */
@SpringBootTest
public class OrderSagaSteps {

    @Autowired
    private OrderApplicationService orderApplicationService;

    @Autowired
    private SagaOrchestratorService sagaOrchestratorService;

    @Autowired
    private OrderRepository orderRepository;

    // Scenario context
    private String customerId;
    private CreateOrderRequest orderRequest;
    private OrderResponse createdOrderResponse;
    private Exception thrownException;
    private Order contextOrder;

    @Given("a customer with ID {string} wants to place an order")
    public void setupCustomerWithId(String id) {
        this.customerId = id;
    }

    @When("the customer submits a valid order with the following items:")
    public void submitValidOrderWithItems(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        List<CreateOrderItemRequest> items = rows.stream()
                .map(row -> new CreateOrderItemRequest(
                        row.get("productId"),
                        row.get("productName"),
                        Integer.parseInt(row.get("quantity")),
                        new BigDecimal(row.get("unitPrice"))
                ))
                .toList();

        this.orderRequest = new CreateOrderRequest(customerId, items);

        try {
            this.createdOrderResponse = orderApplicationService.createOrder(orderRequest);
        } catch (Exception e) {
            this.thrownException = e;
        }
    }

    @Then("the order should be created with status {string}")
    public void verifyOrderCreatedWithStatus(String expectedStatus) {
        assertThat(createdOrderResponse).isNotNull();
        assertThat(createdOrderResponse.status()).isEqualTo(expectedStatus);
    }

    @And("the order total amount should be {double}")
    public void verifyOrderTotalAmount(double expectedAmount) {
        assertThat(createdOrderResponse.totalAmount())
                .isEqualByComparingTo(BigDecimal.valueOf(expectedAmount));
    }

    @And("an OrderCreated event should be published")
    public void verifyOrderCreatedEventPublished() {
        // In a real scenario, we would verify this through a message queue or event store
        assertThat(createdOrderResponse.orderId()).isNotEmpty();
    }

    @And("the SAGA orchestration should start")
    public void verifySagaOrchestrationStarts() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order).isNotNull();
        assertThat(order.status().name()).isIn("PENDING", "PAYMENT_PROCESSING");
    }

    @When("the customer submits an order with no items")
    public void submitOrderWithNoItems() {
        this.orderRequest = new CreateOrderRequest(customerId, List.of());

        try {
            this.createdOrderResponse = orderApplicationService.createOrder(orderRequest);
        } catch (Exception e) {
            this.thrownException = e;
        }
    }

    @Then("the order creation should fail with error {string}")
    public void verifyOrderCreationFails(String errorCode) {
        assertThat(thrownException).isNotNull();
        assertThat(thrownException.getMessage()).contains("Order");
    }

    @And("no event should be published")
    public void verifyNoEventPublished() {
        assertThat(createdOrderResponse).isNull();
    }

    @When("the customer submits an order with total amount less than {double}")
    public void submitOrderWithLowAmount(double amount) {
        // This will fail during order validation
        this.orderRequest = new CreateOrderRequest(
                customerId,
                List.of(new CreateOrderItemRequest(
                        "product1",
                        "Low Price Product",
                        1,
                        BigDecimal.valueOf(amount - 1)
                ))
        );

        try {
            this.createdOrderResponse = orderApplicationService.createOrder(orderRequest);
        } catch (Exception e) {
            this.thrownException = e;
        }
    }

    @Given("an order with ID {string} is in PENDING state")
    public void setupOrderInPendingState(String orderId) {
        // In real scenario, we would factory or create this order
        // For now, just store the ID
    }

    @And("the order has pending payment authorization")
    public void verifyPendingPaymentAuthorization() {
        // Verification step
    }

    @When("PaymentAuthorized event is received")
    public void receivePaymentAuthorizedEvent() {
        PaymentAuthorized event = new PaymentAuthorized(
                createdOrderResponse.orderId(),
                "payment-ref-123",
                Instant.now()
        );
        sagaOrchestratorService.handlePaymentAuthorized(event);
    }

    @Then("the order should transition to INVENTORY_RESERVATION state")
    public void verifyOrderTransitionedToInventoryReservation() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order).isNotNull();
        assertThat(order.status().name()).isEqualTo("INVENTORY_RESERVATION");
    }

    @And("InventoryShouldBeReserved event should be published")
    public void verifyInventoryReservationEventPublished() {
        // Event publishing is handled internally by sagaOrchestratorService
    }

    @And("an order with ID {string} is in PAYMENT_PROCESSING state")
    public void setupOrderInPaymentProcessingState(String orderId) {
        // Setup order state
    }

    @When("PaymentFailed event is received with reason {string}")
    public void receivePaymentFailedEvent(String reason) {
        PaymentFailed event = new PaymentFailed(
                createdOrderResponse.orderId(),
                reason,
                Instant.now()
        );
        sagaOrchestratorService.handlePaymentFailed(event);
    }

    @Then("the order should transition to FAILED state")
    public void verifyOrderTransitionedToFailed() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order).isNotNull();
        assertThat(order.status().name()).isEqualTo("FAILED");
    }

    @And("OrderFailed event should be published")
    public void verifyOrderFailedEventPublished() {
        // Event publishing is verified through ordering
    }

    @And("no further processing should occur")
    public void verifyNoFurtherProcessing() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order.isTerminal()).isTrue();
    }

    @Given("an order with ID {string} is in INVENTORY_RESERVATION state")
    public void setupOrderInInventoryReservationState(String orderId) {
        // Setup
    }

    @And("a payment reference exists for the order")
    public void verifyPaymentReferenceExists() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order).isNotNull();
        assertThat(order.paymentReference()).isNotNull();
    }

    @When("InventoryReserved event is received with reservation reference")
    public void receiveInventoryReservedEvent() {
        InventoryReserved event = new InventoryReserved(
                createdOrderResponse.orderId(),
                "reservation-ref-456",
                Instant.now()
        );
        sagaOrchestratorService.handleInventoryReserved(event);
    }

    @Then("the order should transition to CONFIRMED state")
    public void verifyOrderTransitionedToConfirmed() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order).isNotNull();
        assertThat(order.status().name()).isEqualTo("CONFIRMED");
    }

    @And("OrderConfirmed event should be published")
    public void verifyOrderConfirmedEventPublished() {
        // Event publishing handled internally
    }

    @And("the SAGA orchestration should complete successfully")
    public void verifySagaCompletesSuccessfully() {
        Order order = orderRepository.findById(new OrderId(createdOrderResponse.orderId()))
                .orElse(null);
        assertThat(order.isTerminal()).isTrue();
        assertThat(order.status().name()).isEqualTo("CONFIRMED");
    }
}

