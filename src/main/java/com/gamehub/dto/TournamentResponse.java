package com.gamehub.dto;

import java.time.LocalDateTime;

public record TournamentResponse(
        Long id,
        String name,
        LocalDateTime startDate,
        LocalDateTime endDate,
        LocalDateTime createdAt,
        VenueResponse venue
) {}
