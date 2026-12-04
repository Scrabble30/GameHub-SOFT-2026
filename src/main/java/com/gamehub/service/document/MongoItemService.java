
package com.gamehub.service.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.ItemRequest;
import com.gamehub.dto.ItemResponse;
import com.gamehub.entity.document.ItemDocument;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.ItemDocumentRepository;

@Service
public class MongoItemService {

    private final ItemDocumentRepository itemRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoItemService(
            ItemDocumentRepository itemRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate
    ) {
        this.itemRepository = itemRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
    }

    // Create a new item.
    public ItemResponse createItem(ItemRequest request) {
        Integer externalItemId = request.externalItemId();

        checkExternalItemId(externalItemId, null);

        ItemDocument latestItem = mongoTemplate.findOne(
                new Query()
                        .with(Sort.by(Sort.Direction.DESC, "id"))
                        .limit(1),
                ItemDocument.class
        );

        long currentMaximumId = latestItem == null
                ? 0L
                : latestItem.getId();

        long id = sequenceService.nextId("items", currentMaximumId);

        ItemDocument item = new ItemDocument(
                id,
                externalItemId,
                request.name().trim(),
                request.description(),
                request.goldCost()
        );

        return toResponse(itemRepository.save(item));
    }

    // Retrieve one item by ID.
    public ItemResponse getItemById(Long id) {
        return toResponse(findById(id));
    }

    // Retrieve items using pagination.
    public Page<ItemResponse> getAllItems(Pageable pageable) {
        return itemRepository.findAll(pageable)
                .map(this::toResponse);
    }

    // Update an existing item.
    public ItemResponse updateItem(Long id, ItemRequest request) {
        ItemDocument item = findById(id);

        checkExternalItemId(request.externalItemId(), item.getExternalItemId());

        item.setExternalItemId(request.externalItemId());
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setGoldCost(request.goldCost());

        return toResponse(itemRepository.save(item));
    }

    // Delete an item only when no player game record references it.
    public void deleteItem(Long id) {
        ItemDocument item = findById(id);

        boolean isUsedInGame = mongoTemplate.exists(
                Query.query(
                        Criteria.where("games.playerStats.items.itemId").is(id)
                ),
                MatchDocument.class
        );

        if (isUsedInGame) {
            throw new ResourceConflictException(
                    "The item cannot be deleted because it is used by one or more player game records."
            );
        }

        itemRepository.delete(item);
    }

    // Check whether an external item ID is already assigned to another item.
    private void checkExternalItemId(Integer externalItemId, Integer currentExternalItemId) {
        if (externalItemId == null || externalItemId.equals(currentExternalItemId)) {
            return;
        }

        boolean alreadyExists = mongoTemplate.exists(
                Query.query(Criteria.where("externalItemId").is(externalItemId)),
                ItemDocument.class
        );

        if (alreadyExists) {
            throw new ResourceConflictException(
                    "An item with external id " + externalItemId + " already exists."
            );
        }
    }

    // Find an item or throw a not-found exception.
    private ItemDocument findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item with id " + id + " not found."
                ));
    }

    // Convert a MongoDB document into the API response DTO.
    private ItemResponse toResponse(ItemDocument item) {
        return new ItemResponse(
                item.getId(),
                item.getExternalItemId(),
                item.getName(),
                item.getDescription(),
                item.getGoldCost()
        );
    }
}
