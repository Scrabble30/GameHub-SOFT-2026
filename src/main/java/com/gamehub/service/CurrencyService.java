package com.gamehub.service;

import com.gamehub.enums.Currency;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ExchangeRateUnavailableException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CurrencyService {

    public record Quote(
            Currency currency,
            String rate,
            LocalDate rateDate,
            boolean cached,
            String unitDkk,
            int quantity,
            String unitAmount,
            String totalDkk,
            String totalAmount
    ) {}

    private final ExchangeRateClient client;
    private final BigDecimal unitDkk;

    public CurrencyService(
            ExchangeRateClient client,
            @Value("${ticket.price-dkk:100.00}") BigDecimal unitDkk
    ) {
        this.client = client;
        this.unitDkk = unitDkk.setScale(2, RoundingMode.UNNECESSARY);

        if (this.unitDkk.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Ticket price must be positive."
            );
        }
    }

    public BigDecimal unitDkk() {
        return unitDkk;
    }

    public Quote quote(Currency currency, int quantity) {
        validateQuantity(quantity);

        // DKK behøver ingen omregning.
        BigDecimal rate = BigDecimal.ONE;
        LocalDate rateDate = null;

        // Hent en ny kurs fra Frankfurter for andre valutaer.
        if (currency != Currency.DKK) {
            ExchangeRateClient.Rate exchangeRate = getRate(currency);

            rate = exchangeRate.rate();
            rateDate = exchangeRate.date();
        }

        TicketPriceCalculator.Prices prices =
                TicketPriceCalculator.calculate(unitDkk, quantity, rate);

        return new Quote(
                currency,
                rate.toPlainString(),
                rateDate,
                false,
                prices.unitDkk().toPlainString(),
                quantity,
                prices.unitAmount().toPlainString(),
                prices.totalDkk().toPlainString(),
                prices.totalAmount().toPlainString()
        );
    }

    private void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > 4) {
            throw new BusinessValidationException(
                    "Choose between 1 and 4 tickets."
            );
        }
    }

    private ExchangeRateClient.Rate getRate(Currency currency) {
        try {
            // Hent nye kurser fra Frankfurter.
            List<ExchangeRateClient.Rate> receivedRates = client.latest();

            // Kontrollér svaret, og find den ønskede valuta.
            Map<Currency, ExchangeRateClient.Rate> rates =
                    validateRates(receivedRates);

            return rates.get(currency);

        } catch (Exception exception) {
            throw new ExchangeRateUnavailableException(exception);
        }
    }

    private Map<Currency, ExchangeRateClient.Rate> validateRates(
            List<ExchangeRateClient.Rate> receivedRates
    ) {
        if (receivedRates == null) {
            throw new IllegalStateException("Empty exchange rate response");
        }

        Map<Currency, ExchangeRateClient.Rate> validRates =
                new EnumMap<>(Currency.class);

        for (ExchangeRateClient.Rate rate : receivedRates) {
            if (rate == null
                    || !"DKK".equals(rate.base())
                    || rate.date() == null
                    || rate.rate() == null
                    || rate.rate().signum() <= 0) {

                throw new IllegalStateException(
                        "Invalid exchange rate response"
                );
            }

            // Validate provider data here so it becomes an unavailable-rate response.
            TicketPriceCalculator.validateRate(rate.rate());

            Currency currency = Currency.parse(rate.quote());

            if (currency == Currency.DKK
                    || validRates.put(currency, rate) != null) {

                throw new IllegalStateException(
                        "Unexpected exchange rate"
                );
            }
        }

        if (!validRates.keySet().containsAll(
                List.of(
                        Currency.EUR,
                        Currency.USD,
                        Currency.GBP,
                        Currency.SEK,
                        Currency.NOK
                )
        )) {
            throw new IllegalStateException("Missing exchange rates");
        }

        return validRates;
    }
}
