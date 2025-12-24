package com.sihati.common.exception;

import java.util.List;
import java.util.Map;

/**
 * Exception thrown when input validation fails.
 */
public class ValidationException extends RuntimeException {

    private final Map<String, List<String>> fieldErrors;

    public ValidationException(String message) {
        super(message);
        this.fieldErrors = null;
    }

    public ValidationException(String message, Map<String, List<String>> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors;
    }

    public Map<String, List<String>> getFieldErrors() {
        return fieldErrors;
    }
}
