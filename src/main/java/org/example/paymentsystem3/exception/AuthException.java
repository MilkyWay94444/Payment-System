package org.example.paymentsystem3.exception;


public class AuthException extends BusinessException {
    public AuthException(String message) {
        super(message);
    }

    public AuthException(String message, Throwable cause) {
        super(message, cause);
    }
}