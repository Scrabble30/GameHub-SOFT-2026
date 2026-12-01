package com.gamehub.dto;

public record PlayerGameItemResponse(
        Long gameId,
        Long playerId,
        Integer itemSlot,
        Long itemId,
        Long externalItemId,
        String itemName,
        String description,
        Long goldCost) {
}