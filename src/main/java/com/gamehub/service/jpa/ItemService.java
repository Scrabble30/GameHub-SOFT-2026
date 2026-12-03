package com.gamehub.service.jpa;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.ItemRequest;
import com.gamehub.dto.ItemResponse;
import com.gamehub.entity.jpa.Item;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.ItemMapper;
import com.gamehub.repository.jpa.ItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    @Transactional
    public ItemResponse createItem(ItemRequest request) {
        Integer externalItemId = request.externalItemId();

        if (externalItemId != null && itemRepository.existsByExternalItemId(externalItemId)) {
            throw new ResourceConflictException(
                    "An item with external id " + externalItemId + " already exists.");
        }

        Item item = itemMapper.toEntity(request);

        return itemMapper.toResponse(itemRepository.save(item));
    }

    public ItemResponse getItemById(Long id) {
        return itemMapper.toResponse(getItemOrThrow(id));
    }

    public Page<ItemResponse> getAllItems(Pageable pageable) {
        return itemRepository.findAll(pageable)
                .map(itemMapper::toResponse);
    }

    @Transactional
    public ItemResponse updateItem(Long id, ItemRequest request) {
        Item item = getItemOrThrow(id);
        Integer externalItemId = request.externalItemId();

        // Only check for duplicates when the external id is changing.
        if (externalItemId != null
                && !externalItemId.equals(item.getExternalItemId())
                && itemRepository.existsByExternalItemId(externalItemId)) {
            throw new ResourceConflictException(
                    "An item with external id " + externalItemId + " already exists.");
        }

        item.setExternalItemId(externalItemId);
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setGoldCost(request.goldCost());

        return itemMapper.toResponse(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long id) {
        Item item = getItemOrThrow(id);
        try {
            itemRepository.delete(item);
            // Force the DELETE now so a foreign-key violation is caught here.
            itemRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResourceConflictException(
                    "The item cannot be deleted because it is used by one or more player game records.");
        }
    }

    private Item getItemOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item with id " + id + " not found."));
    }
}
