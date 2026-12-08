package com.gamehub.currency_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import com.gamehub.service.ExchangeRateClient.Rate;
import com.gamehub.service.FrankfurterClient;

/** Calls the real Frankfurter API; run explicitly when internet access is available. */
@EnabledIfSystemProperty(named = "currency.live.tests", matches = "true")
class FrankfurterIntegrationTest {

    @Test
    void returnsFiveExchangeRates() {
        // Arrange
        FrankfurterClient client = new FrankfurterClient("https://api.frankfurter.dev");

        // Act
        List<Rate> rates = client.latest();

        // Assert
        assertEquals(5, rates.size());
    }

    @Test
    void returnsTheExpectedCurrencies() {
        // Arrange
        FrankfurterClient client = new FrankfurterClient("https://api.frankfurter.dev");
        Set<String> expected = Set.of("EUR", "USD", "GBP", "SEK", "NOK");

        // Act
        List<Rate> rates = client.latest();

        // Assert
        assertEquals(expected, rates.stream().map(Rate::quote).collect(Collectors.toSet()));
    }

    @Test
    void allRatesUseDkkAsBaseCurrency() {
        // Arrange
        FrankfurterClient client = new FrankfurterClient("https://api.frankfurter.dev");

        // Act
        List<Rate> rates = client.latest();

        // Assert
        assertTrue(!rates.isEmpty() && rates.stream().allMatch(rate -> "DKK".equals(rate.base())));
    }

    @Test
    void allRatesHaveADate() {
        // Arrange
        FrankfurterClient client = new FrankfurterClient("https://api.frankfurter.dev");

        // Act
        List<Rate> rates = client.latest();

        // Assert
        assertTrue(!rates.isEmpty() && rates.stream().allMatch(rate -> rate.date() != null));
    }

    @Test
    void allRatesArePositive() {
        // Arrange
        FrankfurterClient client = new FrankfurterClient("https://api.frankfurter.dev");

        // Act
        List<Rate> rates = client.latest();

        // Assert
        assertTrue(!rates.isEmpty() && rates.stream().allMatch(rate -> rate.rate() != null && rate.rate().signum() > 0));
    }
}
