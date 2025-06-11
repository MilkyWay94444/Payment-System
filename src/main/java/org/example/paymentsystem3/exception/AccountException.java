package org.example.paymentsystem3.exception;

/**
 * Exception thrown for account-related business errors.
 * This includes issues like insufficient balance, expired accounts,
 * account activation issues, etc.
 */
public class AccountException extends BusinessException {
    public AccountException(String message) {
        super(message);
    }

    public AccountException(String message, Throwable cause) {
        super(message, cause);
    }
}