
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

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.service.graph.GraphVenueService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/neo4j/venues")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphVenueController {

    private final GraphVenueService venues;

    public GraphVenueController(GraphVenueService venues) {
        this.venues = venues;
    }

    @Operation(summary = "List venues from Neo4j")
    @GetMapping
    public Page<VenueResponse> getAll(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return venues.getAll(pageable);
    }

    @Operation(summary = "Get a Neo4j venue by ID")
    @GetMapping("/{id}")
    public VenueResponse getById(@PathVariable Long id) {
        return venues.getById(id);
    }

    @Operation(summary = "Create a Neo4j venue")
    @PostMapping
    public ResponseEntity<VenueResponse> create(@Valid @RequestBody VenueRequest request) {
        VenueResponse venue = venues.create(request);

        return ResponseEntity
                .created(URI.create("/api/neo4j/venues/" + venue.id()))
                .body(venue);
    }

    @Operation(summary = "Update a Neo4j venue")
    @PutMapping("/{id}")
    public VenueResponse update(
            @PathVariable Long id,
            @Valid @RequestBody VenueRequest request) {
        return venues.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j venue")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        venues.delete(id);
        return ResponseEntity.noContent().build();
    }
}
