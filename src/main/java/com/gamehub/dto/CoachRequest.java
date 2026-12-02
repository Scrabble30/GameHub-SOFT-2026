package com.gamehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Fields a client can provide when creating or updating a coach.
public record CoachRequest(
        @NotBlank(message = "Name cannot be empty")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,
        @Size(max = 100, message = "Nickname must be at most 100 characters")
        String nickname,
        @Size(max = 100, message = "Nationality must be at most 100 characters")
        String nationality
) {
    // Normalize text once, as the request enters the application.
    public CoachRequest {
        name = name == null ? null : name.trim();
        nickname = trimToNull(nickname);
        nationality = trimToNull(nationality);
    }

    // Optional fields are treated as absent when blank.
    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
