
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

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.service.graph.GraphPatchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/neo4j/patches")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphPatchController {

    private final GraphPatchService patches;

    public GraphPatchController(GraphPatchService patches) {
        this.patches = patches;
    }

    @Operation(summary = "List patches from Neo4j")
    @GetMapping
    public Page<PatchResponse> getAll(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return patches.getAll(pageable);
    }

    @Operation(summary = "Get a Neo4j patch by ID")
    @GetMapping("/{id}")
    public PatchResponse getById(@PathVariable Long id) {
        return patches.getById(id);
    }

    @Operation(summary = "Create a Neo4j patch")
    @PostMapping
    public ResponseEntity<PatchResponse> create(@Valid @RequestBody PatchRequest request) {
        PatchResponse patch = patches.create(request);

        return ResponseEntity
                .created(URI.create("/api/neo4j/patches/" + patch.id()))
                .body(patch);
    }

    @Operation(summary = "Update a Neo4j patch")
    @PutMapping("/{id}")
    public PatchResponse update(
            @PathVariable Long id,
            @Valid @RequestBody PatchRequest request) {
        return patches.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j patch")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        patches.delete(id);
        return ResponseEntity.noContent().build();
    }
}
