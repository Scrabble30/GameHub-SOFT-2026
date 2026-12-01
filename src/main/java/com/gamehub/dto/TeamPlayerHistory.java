package com.gamehub.dto;

import java.time.LocalDateTime;
import java.util.List;

public record TeamPlayerHistory(long teamId, String teamName, List<Membership> players) {
    public record Membership(long playerId, String nickname, LocalDateTime joinedAt, LocalDateTime leftAt) {
    }
}