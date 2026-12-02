package com.gamehub.dto;

// The coach data returned by the API.
public record CoachResponse(
        Long id,
        String name,
        String nickname,
        String nationality
) { }
