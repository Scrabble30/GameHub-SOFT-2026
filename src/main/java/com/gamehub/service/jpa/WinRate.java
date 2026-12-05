package com.gamehub.service.jpa;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class WinRate {
    private WinRate() {}

    /** A team without results has no win rate yet. */
    public static BigDecimal percent(long wins, long played) {
        if (played == 0) return null;
        return BigDecimal.valueOf(wins).movePointRight(2)
                .divide(BigDecimal.valueOf(played), 2, RoundingMode.HALF_UP);
    }
}
