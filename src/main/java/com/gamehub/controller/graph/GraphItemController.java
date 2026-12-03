
package com.gamehub.controller.graph;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.ItemRequest;
import com.gamehub.dto.ItemResponse;
import com.gamehub.service.graph.GraphItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/neo4j/items")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphItemController {

    private final GraphItemService items;

    public GraphItemController(GraphItemService items) {
        this.items = items;
    }

    @Operation(summary = "List items from Neo4j")
    @GetMapping
    public Page<ItemResponse> getAll(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return items.getAll(pageable);
    }

    @Operation(summary = "Get a Neo4j item by ID")
    @GetMapping("/{id}")
    public ItemResponse getById(@PathVariable Long id) {
        return items.getById(id);
    }

    @Operation(summary = "Create a Neo4j item")
    @PostMapping
    public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemRequest request) {
        ItemResponse item = items.create(request);

        return ResponseEntity
                .created(URI.create("/api/neo4j/items/" + item.id()))
                .body(item);
    }

    @Operation(summary = "Update a Neo4j item")
    @PutMapping("/{id}")
    public ItemResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request) {
        return items.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j item")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        items.delete(id);
        return ResponseEntity.noContent().build();
    }
}
