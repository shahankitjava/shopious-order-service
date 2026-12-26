package org.shahankitturn.shopious.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Data;

/**
 * Application configuration properties for Order Service.
 *
 * Loaded from application.yaml with prefix "shopious.order".
 * Provides type-safe access to configuration values following 12-factor app principle.
 */
@ConfigurationProperties(prefix = "shopious.order")
@Component
@Data
public class OrderServiceProperties {

    /**
     * SAGA orchestration timeout in seconds.
     */
    private long sagaTimeoutSeconds = 300;

    /**
     * Retry policy for SAGA steps (exponential_backoff, linear_backoff, none).
     */
    private String retryPolicy = "exponential_backoff";

    /**
     * Maximum number of retries for SAGA steps.
     */
    private int maxRetries = 3;

    /**
     * Initial backoff in milliseconds for exponential backoff retry policy.
     */
    private long retryBackoffMs = 1000;
}

