package org.example.paymentsystem3.exception;

/**
 * Exception thrown for transaction-related business errors.
 * This includes issues like invalid transaction parameters,
 * mixed sources forbidden, insufficient funds across all sources, etc.
 */
public class TransactionException extends BusinessException {
    public TransactionException(String message) {
        super(message);
    }

    public TransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}