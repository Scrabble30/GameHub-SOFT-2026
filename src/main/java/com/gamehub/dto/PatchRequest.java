package com.gamehub.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Fields a client can provide when creating or updating a patch.
public record PatchRequest(
        @NotBlank(message = "Version cannot be empty")
        @Size(max = 32, message = "Version must be at most 32 characters")
        String version,
        @NotNull(message = "Release date cannot be empty")
        LocalDate releaseDate
) { }
