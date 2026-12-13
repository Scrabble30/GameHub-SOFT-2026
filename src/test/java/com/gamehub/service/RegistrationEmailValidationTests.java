package com.gamehub.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.gamehub.dto.RegistrationRequest;

/**
 * Email format validation tests for user registration.
 * 
 * These tests verify that the registration request DTO rejects invalid email formats
 * using Jakarta Bean Validation annotations. Following AAA (Arrange-Act-Assert) pattern
 * with black-box testing against the public validation interface.
 */
class RegistrationEmailValidationTests {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    @DisplayName("TC-REG-EMAIL-05: Valid email format is accepted")
    void acceptsValidEmail() {
        // Arrange
        RegistrationRequest request = new RegistrationRequest("player@example.com", "ValidPassword123");

        // Act
        Set<ConstraintViolation<RegistrationRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    /**
     * Test: Registration should reject various invalid email formats
     * 
     * Arrange: Create RegistrationRequest with invalid email format
     * Act: Validate the registration request
     * Assert: Verify validation fails with email constraint violation
     */
    @ParameterizedTest
    @ValueSource(strings = {
        "invalidemail.com",           // Missing @
        "invalid.emailcom",            // Missing @ and malformed domain
        "user@",                       // Missing domain
        "@example.com",                // Missing local part
        "user name@example.com",       // Space in local part
        "user@exam ple.com",           // Space in domain
        "user@@example.com",           // Double @
        "user@.com",                   // Missing domain name
        ".user@example.com",           // Starts with dot
        "user.@example.com",           // Ends with dot before @
        "user..name@example.com",      // Double dots in local part
        "not-an-email",                // No @ symbol at all
        "",                            // Empty email
    })
    @DisplayName("TC-REG-EMAIL-02: Invalid email formats are rejected")
    void rejectsInvalidEmailFormats(String invalidEmail) {
        // Arrange
        RegistrationRequest request = new RegistrationRequest(invalidEmail, "ValidPassword123");

        // Act
        Set<ConstraintViolation<RegistrationRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .extracting(v -> v.getPropertyPath().toString())
            .contains("email");
    }
}