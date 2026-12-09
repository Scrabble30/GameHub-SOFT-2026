package com.gamehub.dto;

import java.time.LocalDateTime;

// The team data returned by the API.
public record TeamResponse(Long id, String name, String shortName, LocalDateTime createdAt) { }
