package org.example.paymentsystem3.exception;

/**
 * Exception thrown for card-related business errors.
 * This includes issues like expired cards, insufficient balance,
 * invalid card parameters, etc.
 */
public class CardException extends BusinessException {
    public CardException(String message) {
        super(message);
    }

    public CardException(String message, Throwable cause) {
        super(message, cause);
    }
}