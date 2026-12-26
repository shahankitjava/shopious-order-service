package org.shahankitturn.shopious.shared.exception;

import org.springframework.http.HttpStatus;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Thrown when order validation fails (e.g., empty items, invalid amount).
 */
public class InvalidOrderException extends OrderException {

    public InvalidOrderException(String message) {
        super(message, OrderServiceConstants.ERROR_INVALID_ORDER, HttpStatus.BAD_REQUEST);
    }

    public InvalidOrderException(String message, Throwable cause) {
        super(message, cause, OrderServiceConstants.ERROR_INVALID_ORDER, HttpStatus.BAD_REQUEST);
    }
}

