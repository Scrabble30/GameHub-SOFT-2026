package com.gamehub.mapper;

import com.gamehub.dto.ItemRequest;
import com.gamehub.dto.ItemResponse;
import com.gamehub.entity.jpa.Item;

import org.springframework.stereotype.Component;

@Component
public class ItemMapper {

    // Turn the incoming data into a new entity.
    public Item toEntity(ItemRequest request) {
        return new Item(
                request.externalItemId(),
                request.name().trim(),
                request.description(),
                request.goldCost());
    }

    // Return only the fields included in the API response.
    public ItemResponse toResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getExternalItemId(),
                item.getName(),
                item.getDescription(),
                item.getGoldCost());
    }
}
