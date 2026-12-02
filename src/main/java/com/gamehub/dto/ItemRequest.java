package com.gamehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// Fields a client can provide when creating or updating an item.
public record ItemRequest(
        @Positive(message = "External item id must be greater than zero")
        Integer externalItemId,
        @NotBlank(message = "Name cannot be empty")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,
        @NotNull(message = "Gold cost cannot be empty")
        @PositiveOrZero(message = "Gold cost cannot be negative")
        Integer goldCost
) { }
