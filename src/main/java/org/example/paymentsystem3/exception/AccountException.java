package org.example.paymentsystem3.exception;


public class AccountException extends BusinessException {
    public AccountException(String message) {
        super(message);
    }

    public AccountException(String message, Throwable cause) {
        super(message, cause);
    }
}