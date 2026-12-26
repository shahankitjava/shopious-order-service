Feature: Order Creation and SAGA Orchestration

  As a customer
  I want to place an order
  So that I can purchase products

  Scenario: Successfully create and process an order
    Given a customer with ID "customer123" wants to place an order
    When the customer submits a valid order with the following items:
      | productId | productName | quantity | unitPrice |
      | prod1     | Product 1   | 2        | 50.00     |
      | prod2     | Product 2   | 1        | 30.00     |
    Then the order should be created with status "PENDING"
    And the order total amount should be 130.00
    And an OrderCreated event should be published
    And the SAGA orchestration should start

  Scenario: Reject order with no items
    Given a customer with ID "customer456" wants to place an order
    When the customer submits an order with no items
    Then the order creation should fail with error "INVALID_ORDER"
    And no event should be published

  Scenario: Reject order with total amount below minimum
    Given a customer with ID "customer789" wants to place an order
    When the customer submits an order with total amount less than 10.00
    Then the order creation should fail with error "INVALID_ORDER"

  Scenario: SAGA orchestration completes successfully
    Given an order with ID "order-123456789012345678901234" is in PENDING state
    And the order has pending payment authorization
    When PaymentAuthorized event is received
    Then the order should transition to INVENTORY_RESERVATION state
    And InventoryShouldBeReserved event should be published

  Scenario: SAGA orchestration handles payment failure
    Given an order with ID "order-223456789012345678901234" is in PAYMENT_PROCESSING state
    When PaymentFailed event is received with reason "Insufficient funds"
    Then the order should transition to FAILED state
    And OrderFailed event should be published
    And no further processing should occur

  Scenario: SAGA orchestration completes order after inventory reservation
    Given an order with ID "order-323456789012345678901234" is in INVENTORY_RESERVATION state
    And a payment reference exists for the order
    When InventoryReserved event is received with reservation reference
    Then the order should transition to CONFIRMED state
    And OrderConfirmed event should be published
    And the SAGA orchestration should complete successfully

