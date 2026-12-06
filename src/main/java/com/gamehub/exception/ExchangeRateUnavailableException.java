package com.gamehub.exception;

public class ExchangeRateUnavailableException extends RuntimeException {
    public ExchangeRateUnavailableException(Throwable cause) {
        super("Exchange rates are unavailable. Prices are shown in DKK.", cause);
    }
}
