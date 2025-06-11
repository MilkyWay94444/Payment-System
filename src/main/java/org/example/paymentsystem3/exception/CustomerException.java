package org.example.paymentsystem3.exception;

/**
 * Exception thrown for customer-related business errors.
 * This includes issues like suspicious customer activity,
 * duplicate financial codes, customer not found, etc.
 */
public class CustomerException extends BusinessException {
    public CustomerException(String message) {
        super(message);
    }

    public CustomerException(String message, Throwable cause) {
        super(message, cause);
    }
}