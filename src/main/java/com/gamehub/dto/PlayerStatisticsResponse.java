package com.gamehub.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PlayerStatisticsResponse(
    Long playerId,
    Integer gamesPlayed,
    Integer wins,
    Integer losses,
    BigDecimal winRate,
    Long kills,
    Long deaths,
    Long assists,
    LocalDateTime updatedAt
) {}
