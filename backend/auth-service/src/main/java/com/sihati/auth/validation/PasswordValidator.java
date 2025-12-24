package com.sihati.auth.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for password requirements.
 * Validates that password contains at least one letter and one number.
 */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    // Pattern: at least one letter and at least one digit
    private static final Pattern LETTER_PATTERN = Pattern.compile(".*[a-zA-Z].*");
    private static final Pattern DIGIT_PATTERN = Pattern.compile(".*\\d.*");

    @Override
    public void initialize(ValidPassword constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty()) {
            // Let @NotBlank handle null/empty validation
            return true;
        }

        boolean hasLetter = LETTER_PATTERN.matcher(password).matches();
        boolean hasDigit = DIGIT_PATTERN.matcher(password).matches();

        return hasLetter && hasDigit;
    }
}
