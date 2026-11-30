package com.gamehub.dto;

import java.math.BigDecimal;

public record PlayerStatisticsResponse(
    Long playerId,
    Integer gamesPlayed,
    Integer wins,
    Integer losses,
    BigDecimal winRate
) {}
