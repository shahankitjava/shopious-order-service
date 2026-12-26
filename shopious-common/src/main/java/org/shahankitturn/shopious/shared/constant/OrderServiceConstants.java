package org.shahankitturn.shopious.shared.constant;

import java.math.BigDecimal;

/**
 * Central constants for the Order Service.
 *
 * This class follows the principle of avoiding hardcoded strings throughout the codebase.
 * All magic numbers and string values are defined here for maintainability and consistency.
 */
public final class OrderServiceConstants {

    private OrderServiceConstants() {
        // Private constructor to prevent instantiation
    }

    // ============== SAGA Configuration ==============
    public static final long SAGA_TIMEOUT_SECONDS = 300; // 5 minutes
    public static final int SAGA_MAX_RETRIES = 3;
    public static final long SAGA_RETRY_BACKOFF_MS = 1000; // 1 second initial backoff

    // ============== Message Topics ==============
    public static final String TOPIC_ORDER_CREATED = "order.created";
    public static final String TOPIC_PAYMENT_AUTHORIZATION_REQUESTED = "payment.authorize";
    public static final String TOPIC_PAYMENT_AUTHORIZED = "payment.authorized";
    public static final String TOPIC_PAYMENT_FAILED = "payment.failed";
    public static final String TOPIC_INVENTORY_RESERVE_REQUESTED = "inventory.reserve";
    public static final String TOPIC_INVENTORY_RESERVED = "inventory.reserved";
    public static final String TOPIC_INVENTORY_REJECTED = "inventory.rejected";
    public static final String TOPIC_ORDER_CONFIRMED = "order.confirmed";
    public static final String TOPIC_ORDER_FAILED = "order.failed";
    public static final String TOPIC_ORDER_CANCELLED = "order.cancelled";

    // ============== Message Headers ==============
    public static final String HEADER_TRACE_ID = "X-Trace-Id";
    public static final String HEADER_SPAN_ID = "X-Span-Id";
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_EVENT_TYPE = "X-Event-Type";
    public static final String HEADER_TIMESTAMP = "X-Timestamp";

    // ============== Error Codes ==============
    public static final String ERROR_INVALID_ORDER = "ERR_001_INVALID_ORDER";
    public static final String ERROR_ORDER_NOT_FOUND = "ERR_002_ORDER_NOT_FOUND";
    public static final String ERROR_PAYMENT_FAILED = "ERR_003_PAYMENT_FAILED";
    public static final String ERROR_INVENTORY_UNAVAILABLE = "ERR_004_INVENTORY_UNAVAILABLE";
    public static final String ERROR_SAGA_TIMEOUT = "ERR_005_SAGA_TIMEOUT";
    public static final String ERROR_SAGA_FAILED = "ERR_006_SAGA_FAILED";
    public static final String ERROR_DUPLICATE_ORDER = "ERR_007_DUPLICATE_ORDER";
    public static final String ERROR_INTERNAL_SERVER_ERROR = "ERR_500_INTERNAL_SERVER_ERROR";

    // ============== Validation ==============
    public static final int MIN_ORDER_ITEMS = 1;
    public static final BigDecimal MIN_ORDER_AMOUNT = BigDecimal.valueOf(10.00);
    public static final BigDecimal MAX_ORDER_AMOUNT = BigDecimal.valueOf(999999.99);
    public static final int MAX_ORDER_ITEMS = 100;

    // ============== Customer ID Validation ==============
    public static final int MIN_CUSTOMER_ID_LENGTH = 1;
    public static final int MAX_CUSTOMER_ID_LENGTH = 50;

    // ============== Order ID Validation ==============
    public static final int ORDER_ID_LENGTH = 36; // UUID length

    // ============== Retry Policy ==============
    public static final String RETRY_POLICY_EXPONENTIAL = "exponential_backoff";
    public static final String RETRY_POLICY_LINEAR = "linear_backoff";
    public static final String RETRY_POLICY_NONE = "none";

    // ============== Order Processing Timeouts ==============
    public static final long PAYMENT_PROCESSING_TIMEOUT_MS = 30000; // 30 seconds
    public static final long INVENTORY_RESERVE_TIMEOUT_MS = 30000; // 30 seconds

    // ============== DLQ (Dead Letter Queue) Configuration ==============
    public static final String DLQ_SUFFIX = ".dlq";
    public static final String DLQ_TOPIC_ORDER_FAILED = TOPIC_ORDER_FAILED + DLQ_SUFFIX;
}

