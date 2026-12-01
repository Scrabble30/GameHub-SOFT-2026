package com.gamehub.dto;

public record PlayerGameStatsResponse(
        Long gameId,
        Long playerId,
        String playerNickname,
        Long teamId,
        String teamName,
        Long championId,
        String championName,
        Integer kills,
        Integer deaths,
        Integer assists) {
}