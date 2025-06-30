package org.example.paymentsystem3.exception;

public class UserException extends BusinessException {
    public UserException(String message) {
        super(message);
    }

    public UserException(String message, Throwable cause) {
        super(message, cause);
    }
}