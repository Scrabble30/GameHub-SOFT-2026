package com.gamehub.dto;

import java.time.LocalDate;

// The patch data returned by the API.
public record PatchResponse(
        Long id,
        String version,
        LocalDate releaseDate
) { }
