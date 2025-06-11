package org.example.paymentsystem3.exception;

/**
 * Base exception class for all business-related exceptions in the application.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
