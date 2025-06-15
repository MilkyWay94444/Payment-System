package org.example.paymentsystem3.exception;


public class CustomerException extends BusinessException {
    public CustomerException(String message) {
        super(message);
    }

    public CustomerException(String message, Throwable cause) {
        super(message, cause);
    }
}