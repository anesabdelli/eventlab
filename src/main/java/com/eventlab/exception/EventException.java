package com.eventlab.exception;

/**
 * Exception thrown when event operations fail
 * This includes event creation, update, deletion failures, etc.
 */
public class EventException extends Exception {

    /**
     * Constructs a new EventException with the specified message
     *
     * @param message the detail message explaining the event operation failure
     */
    public EventException(String message) {
        super(message);
    }

    /**
     * Constructs a new EventException with message and cause
     *
     * @param message the detail message
     * @param cause the underlying cause of the exception
     */
    public EventException(String message, Throwable cause) {
        super(message, cause);
    }
}


