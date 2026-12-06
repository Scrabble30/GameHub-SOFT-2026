package com.gamehub.exception;

import com.gamehub.service.CurrencyService;

public class ExchangeRateChangedException extends RuntimeException {
    private final CurrencyService.Quote quote;

    public ExchangeRateChangedException(CurrencyService.Quote quote) {
        super("The exchange rate or ticket price changed. Please review the new total.");
        this.quote = quote;
    }

    public CurrencyService.Quote getQuote() {
        return quote;
    }
}
