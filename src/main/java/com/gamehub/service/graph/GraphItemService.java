
package com.gamehub.service.graph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gamehub.dto.ItemRequest;
import com.gamehub.dto.ItemResponse;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.graph.GraphItemRepository;

@Service
public class GraphItemService {

    private final GraphItemRepository items;

    public GraphItemService(GraphItemRepository items) {
        this.items = items;
    }

    public ItemResponse getById(long id) {
        return items.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item with id " + id + " not found."
                ));
    }

    public Page<ItemResponse> getAll(Pageable pageable) {
        return items.findAll(pageable);
    }

    public ItemResponse create(ItemRequest request) {
        return items.create(request);
    }

    public ItemResponse update(long id, ItemRequest request) {
        return items.update(id, request);
    }

    public void delete(long id) {
        items.delete(id);
    }
}
