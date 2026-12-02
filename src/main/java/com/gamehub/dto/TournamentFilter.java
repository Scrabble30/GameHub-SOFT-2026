package com.gamehub.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

public record TournamentFilter(
        @Schema(description = "Find tournaments whose name contains this text", example = "Worlds")
        String name,

        @Schema(description = "Starts on or after this date and time", example = "2025-01-01T00:00:00")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime startDateGte
) {}
