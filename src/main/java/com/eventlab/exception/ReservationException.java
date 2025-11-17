package com.eventlab.exception;

/**
 * Exception thrown when reservation operations fail
 * This includes insufficient seats, cancellation failures, payment issues, etc.
 */
public class ReservationException extends Exception {

    /**
     * Constructs a new ReservationException with the specified message
     *
     * @param message the detail message explaining the reservation failure
     */
    public ReservationException(String message) {
        super(message);
    }

    /**
     * Constructs a new ReservationException with message and cause
     *
     * @param message the detail message
     * @param cause the underlying cause of the exception
     */
    public ReservationException(String message, Throwable cause) {
        super(message, cause);
    }
}
