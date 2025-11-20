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

    // Static factory methods for common payment errors
    public static PaymentException alreadyPaid() {
        return new PaymentException("This reservation has already been paid.");
    }

    public static PaymentException invalidCard() {
        return new PaymentException("Payment declined: invalid or blocked card.");
    }

    public static PaymentException databaseError(Throwable cause) {
        return new PaymentException("Database error occurred during payment.", cause);
    }

    public static PaymentException bookingConfirmFailed() {
        return new PaymentException("Payment was successful but booking confirmation failed.");
    }
}