package com.gamehub.dto;

// The item data returned by the API.
public record ItemResponse(
        Long id,
        Integer externalItemId,
        String name,
        String description,
        Integer goldCost
) { }
