package com.gamehub.service.jpa;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The number of wins a team or player has out of the matches they played. */
public record WinRate(long wins, long played) {

    public WinRate {
        if (wins < 0 || played < 0 || wins > played) {
            throw new IllegalArgumentException("Wins must be between 0 and matches played.");
        }
    }

    /**
     * Returns the win percentage from 0.00 to 100.00 with two decimals,
     * or null when no matches have been played.
     */
    public BigDecimal percentage() {
        if (played == 0) {
            return null;
        }
        return BigDecimal.valueOf(wins)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(played), 2, RoundingMode.HALF_UP);
    }
}
