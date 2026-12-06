package com.gamehub.enums;

import java.util.Locale;
import com.gamehub.exception.BusinessValidationException;

public enum Currency {
    DKK, EUR, USD, GBP, SEK, NOK;

    public static Currency parse(String value) {
        try {
            return Currency.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessValidationException("Unsupported currency.");
        }
    }
}
