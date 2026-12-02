package com.gamehub.dto;

// The venue data returned by the API.
public record VenueResponse(
        Long id,
        String name,
        String city,
        String country,
        Integer capacity
) { }
