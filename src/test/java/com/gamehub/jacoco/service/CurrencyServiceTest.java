package com.gamehub.jacoco.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import com.gamehub.enums.Currency;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ExchangeRateUnavailableException;
import com.gamehub.service.CurrencyService;
import com.gamehub.service.ExchangeRateClient;
import com.gamehub.service.TicketPriceCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {
    private static final BigDecimal PRICE = new BigDecimal("100.00");
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    @Mock ExchangeRateClient client;
    @Mock TicketPriceCalculator.Prices prices;

    /*  Simulate an unavailable exchange rate service and check that
     EUR is allowed, but the client fails when fetching exchange rates.
     Check that CurrencyService handles the failure. */
    @Test
    void unavailableExchangeRateIsReported() {
        // Arrange
        CurrencyService service = new CurrencyService(client, PRICE);
        when(client.latest()).thenThrow(new IllegalStateException("Service unavailable"));

        // Act
        ExchangeRateUnavailableException error = assertThrows(ExchangeRateUnavailableException.class, () -> service.quote(Currency.EUR, 1));

        // Assert
        assertEquals("Service unavailable", error.getCause().getMessage());
    }

    /* Check that missing or invalid rate data causes an unavailable-rate error.
       The responses come from a mock, not a real exchange rate service. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRateResponses")
    void rejectsMissingOrInvalidRates(String scenario, List<ExchangeRateClient.Rate> rates) {
        // Arrange
        CurrencyService service = new CurrencyService(client, PRICE);
        when(client.latest()).thenReturn(rates);

        // Act
        ExchangeRateUnavailableException error = assertThrows(ExchangeRateUnavailableException.class, () -> service.quote(Currency.EUR, 1));

        // Assert
        assertEquals("Exchange rates are unavailable. Prices are shown in DKK.", error.getMessage());
    }

    /* Check that quantities outside 1 to 4 are rejected
       before the exchange rate client is called. */
    @ParameterizedTest(name = "invalid quantity: {0}")
    @org.junit.jupiter.params.provider.ValueSource(ints = {0, 5})
    void rejectsInvalidQuantityBeforeFetchingRates(int quantity) {
        // Arrange
        CurrencyService service = new CurrencyService(client, PRICE);

        // Act
        BusinessValidationException error = assertThrows(BusinessValidationException.class, () -> service.quote(Currency.EUR, quantity));

        // Assert
        assertEquals("Choose between 1 and 4 tickets.", error.getMessage());
        verifyNoInteractions(client);
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> invalidRateResponses() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of("missing response", null),
                org.junit.jupiter.params.provider.Arguments.of("missing currencies", List.of()),
                org.junit.jupiter.params.provider.Arguments.of("zero rate", List.of(rate("EUR", "0"))));
    }

    private static List<ExchangeRateClient.Rate> validRates() {
        return List.of(rate("EUR", "0.13"), rate("USD", "0.14"), rate("GBP", "0.11"),
                rate("SEK", "1.50"), rate("NOK", "1.55"));
    }

    private static ExchangeRateClient.Rate rate(String currency, String value) {
        ExchangeRateClient.Rate rate = mock(ExchangeRateClient.Rate.class);
        lenient().when(rate.base()).thenReturn("DKK");
        lenient().when(rate.quote()).thenReturn(currency);
        lenient().when(rate.date()).thenReturn(DATE);
        lenient().when(rate.rate()).thenReturn(new BigDecimal(value));
        return rate;
    }
}
