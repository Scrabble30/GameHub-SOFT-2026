package com.gamehub.currency_api;

import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.gamehub.service.TicketPriceCalculator;

@DisplayName("Ticket price calculator")
@Tag("unit")
class TicketPriceCalculatorTest {

    // Checks all four calculated prices for valid inputs.
    @DisplayName("Calculates ticket prices for valid inputs")
    @Tag("calculation")
    @ParameterizedTest(name = "{0}: calculated prices")
    @MethodSource("validPriceCases")
    void calculatesPricesForValidInput(String caseId, BigDecimal priceDkk, int quantity,
            BigDecimal rate, BigDecimal expectedUnitDkk, BigDecimal expectedTotalDkk,
            BigDecimal expectedUnitAmount, BigDecimal expectedTotalAmount) {
        // Arrange
        // JUnit supplies the input and expected prices from validPriceCases.

        // Act
        var prices = TicketPriceCalculator.calculate(priceDkk, quantity, rate);

        // Assert
        assertEquals(expectedUnitDkk, prices.unitDkk());
        assertEquals(expectedTotalDkk, prices.totalDkk());
        assertEquals(expectedUnitAmount, prices.unitAmount());
        assertEquals(expectedTotalAmount, prices.totalAmount());
    }

    // Checks the exception and message for an invalid price, quantity or rate.
    @DisplayName("Rejects invalid price, quantity or rate")
    @Tag("validation")
    @ParameterizedTest(name = "{0}: exception type and error message")
    @MethodSource("invalidPriceCases")
    void rejectsInvalidInput(String caseId, BigDecimal priceDkk, int quantity,
            BigDecimal rate, String expectedMessage) {
        // Arrange
        // JUnit supplies the invalid input and expected message from invalidPriceCases.

        // Act
        Throwable exception = catchThrowable(
                () -> TicketPriceCalculator.calculate(priceDkk, quantity, rate));

        // Assert
        assertNotNull(exception);
        assertEquals(IllegalArgumentException.class, exception.getClass());
        assertEquals(expectedMessage, exception.getMessage());
    }

    // Valid inputs and the four expected prices for each calculation.
    static Stream<Arguments> validPriceCases() {
        // ID, price DKK, quantity, rate, expected unit DKK, total DKK, unit amount, total amount.
        return Stream.of(
                arguments("EP-01 / EP-06", "100.00", 1, "0.1345", "100.00", "100.00", "13.45", "13.45"),
                arguments("EP-02 / EP-10", "100.00", 1, "1", "100.00", "100.00", "100.00", "100.00"),
                arguments("EP-03", "100.00", 1, "1.25", "100.00", "100.00", "125.00", "125.00"),
                arguments("EP-07", "100.00", 2, "0.1345", "100.00", "200.00", "13.45", "26.90"),
                arguments("EP-13", "100.00", 1, "2", "100.00", "100.00", "200.00", "200.00"),
                arguments("EP-16", "100.00", 4, "0.1345", "100.00", "400.00", "13.45", "53.80"),
                arguments("EP-18", "0.01", 1, "1", "0.01", "0.01", "0.01", "0.01"),
                arguments("EP-20", "100.00", 1, "0.134567", "100.00", "100.00", "13.46", "13.46"),
                arguments("EP-21", "100.00", 2, "0.134567", "100.00", "200.00", "13.46", "26.91"),
                arguments("BVA-02", "100.00", 1, "0.0001", "100.00", "100.00", "0.01", "0.01"),
                arguments("BVA-03", "100.00", 1, "1.9999", "100.00", "100.00", "199.99", "199.99"),
                arguments("BVA-05", "100.00", 3, "0.1345", "100.00", "300.00", "13.45", "40.35"),
                arguments("BVA-07", "0.0001", 1, "1", "0.00", "0.00", "0.00", "0.00")
        );
    }

    // Invalid inputs and the error message expected for each input.
    static Stream<Arguments> invalidPriceCases() {
        return Stream.of(
                arguments("EP-04", "100.00", 1, "0", "Exchange rate must be greater than 0 and at most 2."),
                arguments("EP-05", "100.00", 1, "-0.5", "Exchange rate must be greater than 0 and at most 2."),
                arguments("EP-08", "100.00", 0, "0.1345", "Quantity must be between 1 and 4."),
                arguments("EP-09", "100.00", 5, "0.1345", "Quantity must be between 1 and 4."),
                arguments("EP-11", "0.00", 1, "1", "Ticket price must be greater than 0 DKK."),
                arguments("EP-12", "-100.00", 1, "1", "Ticket price must be greater than 0 DKK."),
                arguments("EP-14", "100.00", 1, "2.01", "Exchange rate must be greater than 0 and at most 2."),
                arguments("EP-15", "100.00", 1, null, "Exchange rate must be greater than 0 and at most 2."),
                arguments("EP-17", "100.00", -1, "0.1345", "Quantity must be between 1 and 4."),
                arguments("EP-19", null, 1, "1", "Ticket price must be greater than 0 DKK."),
                arguments("BVA-01", "100.00", 1, "-0.0001", "Exchange rate must be greater than 0 and at most 2."),
                arguments("BVA-04", "100.00", 1, "2.0001", "Exchange rate must be greater than 0 and at most 2."),
                arguments("BVA-06", "-0.01", 1, "1", "Ticket price must be greater than 0 DKK.")
        );
    }
}
