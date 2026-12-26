package org.shahankitturn.shopious.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for all Order Service specific exceptions.
 *
 * This abstract class provides:
 * - Error code for API responses
 * - HTTP status for proper HTTP error responses
 * - Structured error handling through subclasses
 */
public abstract class OrderException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus httpStatus;

    protected OrderException(String message, String errorCode, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    protected OrderException(String message, Throwable cause, String errorCode, HttpStatus httpStatus) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}

