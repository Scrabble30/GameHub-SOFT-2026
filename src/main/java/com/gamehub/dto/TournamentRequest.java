package com.gamehub.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TournamentRequest(
    @NotBlank(message = "Name cannot be empty")
    @Size(max = 200, message = "Name must be at most 200 characters")
    String name,
    LocalDateTime startDate,
    LocalDateTime endDate,
    Long venueId
) {}
