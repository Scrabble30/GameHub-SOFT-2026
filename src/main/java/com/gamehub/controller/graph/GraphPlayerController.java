package com.gamehub.controller.graph;

import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerStatisticsResponse;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.service.graph.GraphPlayerService;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Player API backed by Neo4j. */
@RestController
@RequestMapping("/api/neo4j/players")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphPlayerController {
    private final GraphPlayerService players;

    public GraphPlayerController(GraphPlayerService players) {
        this.players = players;
    }

    @Operation(summary = "List players from Neo4j")
    @GetMapping
    public Page<PlayerResponse> getAll(@ParameterObject @ModelAttribute PlayerFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return players.getAll(filter, pageable);
    }

    @Operation(summary = "Get a Neo4j player by ID")
    @GetMapping("/{id}")
    public PlayerResponse getById(@PathVariable Long id) {
        return players.getById(id);
    }

    @Operation(summary = "Find a Neo4j player by nickname")
    @GetMapping("/lookup")
    public PlayerResponse getByNickname(@RequestParam String nickname) {
        return players.getByNickname(nickname);
    }

    @Operation(summary = "Get Neo4j player statistics")
    @GetMapping("/{id}/statistics")
    public PlayerStatisticsResponse getStatistics(@PathVariable Long id) {
        return players.getStatistics(id);
    }

    @Operation(summary = "Get a player's team history from Neo4j")
    @GetMapping("/{id}/teams")
    public PlayerTeamHistory getTeamHistory(@PathVariable Long id) {
        return players.getTeamHistory(id);
    }

    @Operation(summary = "Create a Neo4j player")
    @PostMapping
    public ResponseEntity<PlayerResponse> create(@Valid @RequestBody PlayerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(players.create(request));
    }

    @Operation(summary = "Update a Neo4j player")
    @PutMapping("/{id}")
    public PlayerResponse update(@PathVariable Long id, @Valid @RequestBody PlayerRequest request) {
        return players.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j player")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        players.delete(id);
        return ResponseEntity.noContent().build();
    }

}
