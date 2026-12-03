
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

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.service.graph.GraphCoachService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Coach API backed by Neo4j. */
@RestController
@RequestMapping("/api/neo4j/coaches")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphCoachController {

    private final GraphCoachService coaches;

    public GraphCoachController(GraphCoachService coaches) {
        this.coaches = coaches;
    }

    @Operation(summary = "List coaches from Neo4j")
    @GetMapping
    public Page<CoachResponse> getAll(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return coaches.getAll(pageable);
    }

    @Operation(summary = "Get a Neo4j coach by ID")
    @GetMapping("/{id}")
    public CoachResponse getById(@PathVariable Long id) {
        return coaches.getById(id);
    }

    @Operation(summary = "Create a Neo4j coach")
    @PostMapping
    public ResponseEntity<CoachResponse> create(@Valid @RequestBody CoachRequest request) {
        CoachResponse coach = coaches.create(request);

        return ResponseEntity
                .created(URI.create("/api/neo4j/coaches/" + coach.id()))
                .body(coach);
    }

    @Operation(summary = "Update a Neo4j coach")
    @PutMapping("/{id}")
    public CoachResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CoachRequest request) {
        return coaches.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j coach")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        coaches.delete(id);
        return ResponseEntity.noContent().build();
    }
}
