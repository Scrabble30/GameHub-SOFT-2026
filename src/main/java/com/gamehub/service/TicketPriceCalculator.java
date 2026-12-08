package com.gamehub.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class TicketPriceCalculator {

    // A broad safety limit for the currencies currently supported by GameHub.
    // This is an application rule, not a guarantee of a realistic market rate.
    private static final BigDecimal MAX_RATE = new BigDecimal("2");

    public record Prices(
            BigDecimal unitDkk,
            BigDecimal totalDkk,
            BigDecimal unitAmount,
            BigDecimal totalAmount
    ) {}

    private TicketPriceCalculator() {}

    public static Prices calculate(
            BigDecimal unitDkk,
            int quantity,
            BigDecimal rate
    ) {
        if (unitDkk == null || unitDkk.signum() <= 0) {
            throw new IllegalArgumentException("Ticket price must be greater than 0 DKK.");
        }
        if (quantity < 1 || quantity > 4) {
            throw new IllegalArgumentException("Quantity must be between 1 and 4.");
        }
        validateRate(rate);

        // Price for one ticket in DKK
        BigDecimal pricePerTicketDkk = round(unitDkk);

        // Total price for all tickets in DKK
        BigDecimal totalPriceDkk = round(
                unitDkk.multiply(BigDecimal.valueOf(quantity))
        );

        // Price for one ticket in the selected currency
        BigDecimal pricePerTicket = round(
                unitDkk.multiply(rate)
        );

        // Total price in the selected currency
        BigDecimal totalPrice = round(
                totalPriceDkk.multiply(rate)
        );

        return new Prices(
                pricePerTicketDkk,
                totalPriceDkk,
                pricePerTicket,
                totalPrice
        );
    }

    static void validateRate(BigDecimal rate) {
        if (rate == null || rate.signum() <= 0 || rate.compareTo(MAX_RATE) > 0) {
            throw new IllegalArgumentException("Exchange rate must be greater than 0 and at most 2.");
        }
    }

    private static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
