package org.shahankitturn.shopious.shared.exception;

import org.springframework.http.HttpStatus;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Thrown when a SAGA orchestration fails (e.g., payment failed, inventory unavailable).
 */
public class SagaExecutionException extends OrderException {

    public SagaExecutionException(String message) {
        super(message, OrderServiceConstants.ERROR_SAGA_FAILED, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public SagaExecutionException(String message, Throwable cause) {
        super(message, cause, OrderServiceConstants.ERROR_SAGA_FAILED, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

