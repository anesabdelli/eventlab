package com.eventlab.exception;

/**
 * Exception thrown when authentication fails
 * This includes login failures, invalid credentials, etc.
 */
public class AuthenticationException extends Exception {

    /**
     * Constructs a new AuthenticationException with the specified message
     *
     * @param message the detail message explaining the authentication failure
     */
    public AuthenticationException(String message) {
        super(message);
    }

    /**
     * Constructs a new AuthenticationException with message and cause
     *
     * @param message the detail message
     * @param cause the underlying cause of the exception
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
