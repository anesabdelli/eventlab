package com.eventlab.exception;

/**
 * Exception thrown when payment operations fail
 * This includes payment processing failures, refund issues, etc.
 */
public class PaymentException extends Exception {

    /**
     * Constructs a new PaymentException with the specified message
     *
     * @param message the detail message explaining the payment failure
     */
    public PaymentException(String message) {
        super(message);
    }

    /**
     * Constructs a new PaymentException with message and cause
     *
     * @param message the detail message
     * @param cause the underlying cause of the exception
     */
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}