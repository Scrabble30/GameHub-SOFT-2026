package com.gamehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Fields a client can provide when creating or updating a venue.
public record VenueRequest(
        @NotBlank(message = "Name cannot be empty")
        @Size(max = 200, message = "Name must be at most 200 characters")
        String name,
        @NotBlank(message = "City cannot be empty")
        @Size(max = 100, message = "City must be at most 100 characters")
        String city,
        @NotBlank(message = "Country cannot be empty")
        @Size(max = 100, message = "Country must be at most 100 characters")
        String country,
        @Positive(message = "Capacity must be greater than zero")
        Integer capacity
) { }
