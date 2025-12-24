package com.sihati.auth.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PasswordValidator.
 */
class PasswordValidatorTest {

    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PasswordValidator();
        validator.initialize(null);
    }

    @ParameterizedTest
    @DisplayName("Valid passwords should pass validation")
    @ValueSource(strings = {
            "Password1",
            "abc12345",
            "12345abc",
            "a1b2c3d4",
            "SecurePass123",
            "Test1234!@#"
    })
    void validPasswords_shouldPass(String password) {
        assertTrue(validator.isValid(password, null),
                "Password '" + password + "' should be valid");
    }

    @ParameterizedTest
    @DisplayName("Passwords without letters should fail validation")
    @ValueSource(strings = {
            "12345678",
            "123456789012",
            "!@#$%^&*"
    })
    void passwordsWithoutLetters_shouldFail(String password) {
        assertFalse(validator.isValid(password, null),
                "Password '" + password + "' should be invalid (no letters)");
    }

    @ParameterizedTest
    @DisplayName("Passwords without numbers should fail validation")
    @ValueSource(strings = {
            "abcdefgh",
            "Password",
            "NoNumbers"
    })
    void passwordsWithoutNumbers_shouldFail(String password) {
        assertFalse(validator.isValid(password, null),
                "Password '" + password + "' should be invalid (no numbers)");
    }

    @Test
    @DisplayName("Null password should pass (let @NotBlank handle it)")
    void nullPassword_shouldPass() {
        assertTrue(validator.isValid(null, null));
    }

    @Test
    @DisplayName("Empty password should pass (let @NotBlank handle it)")
    void emptyPassword_shouldPass() {
        assertTrue(validator.isValid("", null));
    }
}
