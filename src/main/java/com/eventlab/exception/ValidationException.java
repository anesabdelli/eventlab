package com.eventlab.exception;

/**
 * Exception thrown when data validation fails
 * This includes invalid email, password, date formats, etc.
 */
public class ValidationException extends Exception {

    /**
     * Constructs a new ValidationException with the specified message
     *
     * @param message the detail message explaining the validation failure
     */
    public ValidationException(String message) {
        super(message);
    }

    /**
     * Constructs a new ValidationException with message and cause
     *
     * @param message the detail message
     * @param cause the underlying cause of the exception
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}