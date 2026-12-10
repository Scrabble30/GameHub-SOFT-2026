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
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {
    private static final BigDecimal PRICE = new BigDecimal("100.00");
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    @Mock ExchangeRateClient client;
    @Mock TicketPriceCalculator.Prices prices;

    /* Check that a DKK quote uses rate 1 and the mocked price.
       The exchange rate client must not be called. */
    @Test
    void dkkDoesNotFetchExchangeRates() {
        // Arrange
        CurrencyService service = new CurrencyService(client, PRICE);
        
        // Supply the prices that the mocked calculator will return.
        when(prices.unitDkk()).thenReturn(PRICE);
        when(prices.totalDkk()).thenReturn(new BigDecimal("200.00"));
        when(prices.unitAmount()).thenReturn(PRICE);
        when(prices.totalAmount()).thenReturn(new BigDecimal("200.00"));
        // Replace the real calculator for this test.
        try (MockedStatic<TicketPriceCalculator> calculator = mockStatic(TicketPriceCalculator.class)) {
            calculator.when(() -> TicketPriceCalculator.calculate(PRICE, 2, BigDecimal.ONE)).thenReturn(prices);

            // Act
            CurrencyService.Quote quote = service.quote(Currency.DKK, 2);

            // Assert
            assertEquals(Currency.DKK, quote.currency());
            assertEquals("1", quote.rate());
            assertNull(quote.rateDate());
            assertEquals("200.00", quote.totalAmount());
            verifyNoInteractions(client);
        }
    }

    /* Check that an EUR quote uses the rate and date from the mocked client
       and returns the amounts supplied by the mocked price calculator. */
    @Test
    void foreignCurrencyUsesTheSuppliedRateAndDate() {
        // Arrange
        CurrencyService service = new CurrencyService(client, PRICE);
        BigDecimal rate = new BigDecimal("0.13");
        // The client returns mocked exchange rates.
        List<ExchangeRateClient.Rate> rates = validRates();
        when(client.latest()).thenReturn(rates);
        // The calculator returns these amounts for the quote.
        when(prices.unitDkk()).thenReturn(PRICE);
        when(prices.totalDkk()).thenReturn(new BigDecimal("200.00"));
        when(prices.unitAmount()).thenReturn(new BigDecimal("13.00"));
        when(prices.totalAmount()).thenReturn(new BigDecimal("26.00"));
        try (MockedStatic<TicketPriceCalculator> calculator = mockStatic(TicketPriceCalculator.class)) {
            calculator.when(() -> TicketPriceCalculator.calculate(PRICE, 2, rate)).thenReturn(prices);

            // Act
            CurrencyService.Quote quote = service.quote(Currency.EUR, 2);

            // Assert
            assertEquals(Currency.EUR, quote.currency());
            assertEquals("0.13", quote.rate());
            assertEquals(DATE, quote.rateDate());
            assertEquals("13.00", quote.unitAmount());
            assertEquals("26.00", quote.totalAmount());
        }
    }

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
