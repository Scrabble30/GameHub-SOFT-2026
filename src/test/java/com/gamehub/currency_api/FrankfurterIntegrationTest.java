package com.gamehub.currency_api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.gamehub.service.ExchangeRateClient.Rate;
import com.gamehub.service.FrankfurterClient;


/* Testing if our "services/FrankfurterClient" can fetch exchange rates from the Frankfurter API */

@DisplayName("Frankfurter API integration")
@Tag("integration")
class FrankfurterIntegrationTest {
    // Checks that Frankfurter returns the currencies and rate data GameHub needs.
    @Test
    @DisplayName("Fetches exchange rates from Frankfurter")
    void fetchesExchangeRates() {
        // Arrange
        FrankfurterClient client = new FrankfurterClient("https://api.frankfurter.dev");

        // Act
        List<Rate> rates = client.latest();

        // Assert
        assertNotNull(rates);
        assertEquals(5, rates.size());
        assertThat(rates).extracting(Rate::quote)
                .containsExactlyInAnyOrder("EUR", "USD", "GBP", "SEK", "NOK");
        assertThat(rates).extracting(Rate::base).containsOnly("DKK");
        assertThat(rates).extracting(Rate::date).doesNotContainNull();
        assertThat(rates).extracting(Rate::rate)
                .doesNotContainNull()
                .allMatch(rate -> rate.signum() > 0);
    }
}
