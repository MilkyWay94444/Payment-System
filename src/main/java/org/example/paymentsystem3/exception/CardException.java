package org.example.paymentsystem3.exception;


public class CardException extends BusinessException {
    public CardException(String message) {
        super(message);
    }

    public CardException(String message, Throwable cause) {
        super(message, cause);
    }
}