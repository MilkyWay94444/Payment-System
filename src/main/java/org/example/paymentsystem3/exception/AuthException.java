package org.example.paymentsystem3.exception;

/**
 * Exception thrown for authentication and authorization related business errors.
 * This includes issues like invalid tokens, account disabled,
 * username already exists, etc.
 */
public class AuthException extends BusinessException {
    public AuthException(String message) {
        super(message);
    }

    public AuthException(String message, Throwable cause) {
        super(message, cause);
    }
}