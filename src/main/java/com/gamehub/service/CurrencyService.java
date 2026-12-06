package com.gamehub.service;

import com.gamehub.enums.Currency;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.gamehub.exception.ExchangeRateUnavailableException;

@Service
public class CurrencyService {
    public record Quote(Currency currency, String rate, LocalDate rateDate, boolean cached,
                        String unitDkk, int quantity, String unitAmount,
                        String totalDkk, String totalAmount) {}

    private final ExchangeRateClient client;
    private final Clock clock;
    private final Duration cacheDuration;
    private final BigDecimal unitDkk;
    private Map<Currency, ExchangeRateClient.Rate> rates = Map.of();
    private Instant fetchedAt;

    public CurrencyService(ExchangeRateClient client, Clock clock,
            @Value("${currency.cache-duration:PT1H}") Duration cacheDuration,
            @Value("${ticket.price-dkk:100.00}") BigDecimal unitDkk) {
        this.client = client;
        this.clock = clock;
        this.cacheDuration = cacheDuration;
        this.unitDkk = unitDkk.setScale(2, RoundingMode.UNNECESSARY);
        if (this.unitDkk.signum() <= 0 || cacheDuration.isNegative() || cacheDuration.isZero()) {
            throw new IllegalArgumentException("Ticket price and cache duration must be positive.");
        }
    }

    public BigDecimal unitDkk() {
        return unitDkk;
    }

    public Quote quote(Currency currency, int quantity) {
        if (quantity < 1 || quantity > 4) {
            throw new com.gamehub.exception.BusinessValidationException("Choose between 1 and 4 tickets.");
        }
        BigDecimal rate = BigDecimal.ONE;
        LocalDate date = null;
        boolean cached = false;
        if (currency != Currency.DKK) {
            RateResult result = getRate(currency);
            rate = result.rate().rate();
            date = result.rate().date();
            cached = result.cached();
        }
        BigDecimal totalDkk = unitDkk.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        return new Quote(currency, rate.toPlainString(), date, cached,
                unitDkk.setScale(2, RoundingMode.HALF_UP).toPlainString(), quantity,
                unitDkk.multiply(rate).setScale(2, RoundingMode.HALF_UP).toPlainString(),
                totalDkk.toPlainString(), totalDkk.multiply(rate).setScale(2, RoundingMode.HALF_UP).toPlainString());
    }

    private record RateResult(ExchangeRateClient.Rate rate, boolean cached) {}

    private synchronized RateResult getRate(Currency currency) {
        Instant now = clock.instant();
        boolean current = fetchedAt != null && now.isBefore(fetchedAt.plus(cacheDuration));
        if (current && rates.containsKey(currency)) {
            return new RateResult(rates.get(currency), true);
        }
        try {
            List<ExchangeRateClient.Rate> received = client.latest();
            if (received == null) throw new IllegalStateException("Empty exchange rate response");
            Map<Currency, ExchangeRateClient.Rate> updated = new EnumMap<>(Currency.class);
            for (ExchangeRateClient.Rate rate : received) {
                if (rate == null || !"DKK".equals(rate.base()) || rate.date() == null
                        || rate.rate() == null || rate.rate().signum() <= 0) {
                    throw new IllegalStateException("Invalid exchange rate response");
                }
                Currency key = Currency.parse(rate.quote());
                if (key == Currency.DKK || updated.put(key, rate) != null) {
                    throw new IllegalStateException("Unexpected exchange rate");
                }
            }
            if (!updated.keySet().containsAll(List.of(Currency.EUR, Currency.USD, Currency.GBP, Currency.SEK, Currency.NOK))) {
                throw new IllegalStateException("Missing exchange rates");
            }
            rates = Map.copyOf(updated);
            fetchedAt = now;
            return new RateResult(rates.get(currency), false);
        } catch (Exception exception) {
            if (rates.containsKey(currency)) return new RateResult(rates.get(currency), true);
            throw new ExchangeRateUnavailableException(exception);
        }
    }
}
