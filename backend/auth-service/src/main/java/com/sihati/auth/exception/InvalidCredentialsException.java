package com.sihati.auth.exception;

/**
 * Exception thrown when login credentials are invalid.
 * Uses a generic message to prevent user enumeration attacks.
 */
public class InvalidCredentialsException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Invalid email or password";

    public InvalidCredentialsException() {
        super(DEFAULT_MESSAGE);
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
