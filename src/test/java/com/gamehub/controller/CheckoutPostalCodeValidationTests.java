package com.gamehub.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.stream.Stream;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.gamehub.dto.CheckoutRequest;

@DisplayName("Checkout postal code validation")
class CheckoutPostalCodeValidationTests {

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

    // Valid postal codes: each value must pass validation.
    static Stream<Arguments> validPostalCodes() {
        return Stream.of(
                arguments("TC-CHECK-POST-01: four digits", "2100"),
                arguments("TC-CHECK-POST-10: four zeroes", "0000"));
    }

    @ParameterizedTest(name = "{0}: accepts {1}")
    @MethodSource("validPostalCodes")
    @DisplayName("TC-CHECK-POST-01, TC-CHECK-POST-10: Checkout accepts valid postal codes")
    void acceptsFourDigits(String caseId, String postalCode) {
        // Arrange
        // JUnit supplies the postal code from validPostalCodes.

        // Act
        var violations = validator.validateValue(CheckoutRequest.class, "holderZip", postalCode);

        // Assert
        assertTrue(violations.isEmpty());
    }

    // Each invalid postal code and the validation rule it must break.
    static Stream<Arguments> invalidPostalCodes() {
        return Stream.of(
                arguments("TC-CHECK-POST-02: too short", "123", "Pattern"),
                arguments("TC-CHECK-POST-03: too long", "12345", "Pattern"),
                arguments("TC-CHECK-POST-04: letter", "12A4", "Pattern"),
                arguments("TC-CHECK-POST-05a: empty", "", "NotBlank"),
                arguments("TC-CHECK-POST-05b / 06: missing or null value", null, "NotBlank"),
                arguments("TC-CHECK-POST-07: whitespace only", "    ", "NotBlank"),
                arguments("TC-CHECK-POST-08: internal space", "21 0", "Pattern"),
                arguments("TC-CHECK-POST-09: special character", "21-0", "Pattern"),
                arguments("TC-CHECK-POST-11: non-ASCII digits", "２１００", "Pattern"));
    }

    @ParameterizedTest(name = "{0}: rejects {1}")
    @MethodSource("invalidPostalCodes")
    @DisplayName("TC-CHECK-POST-02, TC-CHECK-POST-03, TC-CHECK-POST-04, TC-CHECK-POST-05a, TC-CHECK-POST-05b / 06, TC-CHECK-POST-07, TC-CHECK-POST-08, TC-CHECK-POST-09, TC-CHECK-POST-11: Checkout rejects invalid postal codes")
    void rejectsInvalidPostalCode(String caseId, String postalCode,
            String expectedRule) {
        // Arrange
        // JUnit supplies the postal code and expected rule from invalidPostalCodes.

        // Act
        var violations = validator.validateValue(CheckoutRequest.class, "holderZip", postalCode);

        // Assert
        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsOnly("holderZip");
        assertThat(violations)
                .extracting(violation -> violation.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName())
                .contains(expectedRule);
    }
}
