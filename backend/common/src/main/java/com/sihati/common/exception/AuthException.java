package com.sihati.common.exception;

/**
 * Exception thrown for authentication and authorization failures.
 */
public class AuthException extends RuntimeException {

    private final AuthErrorType errorType;

    public AuthException(String message) {
        super(message);
        this.errorType = AuthErrorType.AUTHENTICATION_FAILED;
    }

    public AuthException(String message, AuthErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public AuthErrorType getErrorType() {
        return errorType;
    }

    public enum AuthErrorType {
        AUTHENTICATION_FAILED,
        INVALID_TOKEN,
        TOKEN_EXPIRED,
        INSUFFICIENT_PERMISSIONS,
        ACCOUNT_DISABLED,
        ACCOUNT_LOCKED
    }
}
