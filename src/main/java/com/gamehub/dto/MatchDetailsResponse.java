package com.gamehub.dto;

import java.time.LocalDateTime;

import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;

public record MatchDetailsResponse(
        Long id,
        Long tournamentId,
        Long teamAId,
        String teamAName,
        Long teamBId,
        String teamBName,
        MatchFormat format,
        MatchStatus status,
        Long winnerTeamId,
        LocalDateTime scheduledAt,
        LocalDateTime createdAt) {
}