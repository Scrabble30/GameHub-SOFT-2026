package com.gamehub.dto;

import java.math.BigDecimal;

public record TeamWinRateResponse(
        long matchesWon,
        long matchesPlayed,
        BigDecimal winRatePercent
) {}
