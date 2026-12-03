package com.gamehub.controller.jpa;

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
import com.gamehub.service.jpa.ItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/items")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "Create an item")
    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
            @Valid @RequestBody ItemRequest request) {

        ItemResponse response = itemService.createItem(request);

        return ResponseEntity
                .created(URI.create("/api/mysql/items/" + response.id()))
                .body(response);
    }

    @Operation(summary = "Get an item by ID")
    @GetMapping("/{id}")
    public ItemResponse getItemById(@PathVariable Long id) {
        return itemService.getItemById(id);
    }

    @Operation(summary = "List items")
    @GetMapping
    public Page<ItemResponse> getAllItems(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return itemService.getAllItems(pageable);
    }

    @Operation(summary = "Update an item")
    @PutMapping("/{id}")
    public ItemResponse updateItem(
            @PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return itemService.updateItem(id, request);
    }

    @Operation(summary = "Delete an item")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
