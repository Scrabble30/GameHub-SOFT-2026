package com.gamehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.stream.Stream;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.gamehub.dto.RegistrationRequest;
import com.gamehub.repository.AppUserRepository;

/**
 * Black-box tests for the registration password rule (SRS v2): required, at least 8 characters
 * and at most 72 UTF-8 bytes. A password is accepted only if it passes both the request
 * validation and the registration service.
 */
class RegistrationPasswordValidationTests {

    private static final String EMAIL = "player@example.com";

    // Passwords that must be accepted: at the minimum, above it, and up to the 72-byte maximum.
    // "é" takes 2 bytes in UTF-8, so 36 of them reach exactly 72 bytes.
    static Stream<Arguments> validPasswords() {
        return Stream.of(
                Arguments.of("8 characters (minimum)", "12345678"),
                Arguments.of("9 characters (above minimum)", "123456789"),
                Arguments.of("representative password", "GameHub123"),
                Arguments.of("71 ASCII bytes", "A".repeat(71)),
                Arguments.of("72 ASCII bytes (maximum)", "A".repeat(72)),
                Arguments.of("71 UTF-8 bytes", "é".repeat(35) + "A"),
                Arguments.of("72 UTF-8 bytes (maximum)", "é".repeat(36)));
    }

    // Passwords that must be rejected: too short, too many bytes, or empty.
    // The 37-character "é" case is rejected because the limit counts bytes, not characters.
    static Stream<Arguments> invalidPasswords() {
        return Stream.of(
                Arguments.of("7 characters (below minimum)", "1234567"),
                Arguments.of("73 ASCII bytes", "A".repeat(73)),
                Arguments.of("73 UTF-8 bytes in 37 characters", "é".repeat(36) + "A"),
                Arguments.of("empty password", ""));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validPasswords")
    @DisplayName("TC-REG-PASS-03: Valid password formats are accepted")
    void acceptsValidPassword(String scenario, String password) {
        // Arrange
        // (password supplied by the test case)

        // Act
        boolean accepted = isAccepted(password);

        // Assert: a valid password is accepted
        assertThat(accepted).isTrue();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPasswords")
    @DisplayName("TC-REG-PASS-02: Invalid password formats are rejected")
    void rejectsInvalidPassword(String scenario, String password) {
        // Arrange
        // (password supplied by the test case)

        // Act
        boolean accepted = isAccepted(password);

        // Assert: an invalid password is rejected
        assertThat(accepted).isFalse();
    }

    @Test
    @DisplayName("TC-REG-PASS-01: Omitted password is rejected")
    void rejectsOmittedPassword() {
        // Arrange: the password field is missing from the request
        String omittedPassword = null;

        // Act
        boolean accepted = isAccepted(omittedPassword);

        // Assert: a password is required, so null is rejected
        assertThat(accepted).isFalse();
    }

    // A password is accepted only if both the request validation and the service accept it.
    private static boolean isAccepted(String password) {
        //if there is an error her, if the error in "passesRequestValidation" or "passesRegistrationService" ? 
        return passesRequestValidation(password) && passesRegistrationService(password);
    }

    // Checks the length rules on the request (required, 8 to 72 characters).
    private static boolean passesRequestValidation(String password) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            return validator.validate(new RegistrationRequest(EMAIL, password)).isEmpty();
        }
    }

    // Checks the 72-byte rule in the service; the database and encoder are mocked.
    private static boolean passesRegistrationService(String password) {
        RegistrationService service = new RegistrationService(
                mock(AppUserRepository.class), mock(PasswordEncoder.class));
        try {
            service.register(EMAIL, password);
            return true;
        } catch (ResponseStatusException exception) {
            return false;
        }
    }
}
