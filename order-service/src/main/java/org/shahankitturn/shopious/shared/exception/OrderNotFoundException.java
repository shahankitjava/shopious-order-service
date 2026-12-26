package org.shahankitturn.shopious.shared.exception;

import org.springframework.http.HttpStatus;
import org.shahankitturn.shopious.shared.constant.OrderServiceConstants;

/**
 * Thrown when an order cannot be found in the database.
 */
public class OrderNotFoundException extends OrderException {

    public OrderNotFoundException(String message) {
        super(message, OrderServiceConstants.ERROR_ORDER_NOT_FOUND, HttpStatus.NOT_FOUND);
    }
}

