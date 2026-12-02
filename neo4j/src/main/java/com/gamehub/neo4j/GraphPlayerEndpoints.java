package com.gamehub.neo4j;

import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.service.GraphPlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import org.springframework.web.server.ResponseStatusException;

/** Player API routes reserved for the Neo4j implementation. */
@RestController
@RequestMapping("/api/graph/players")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphPlayerEndpoints {
    private final GraphPlayerService players;

    public GraphPlayerEndpoints(GraphPlayerService players) {
        this.players = players;
    }

    @Operation(summary = "List players from Neo4j (not implemented yet)")
    @GetMapping
    public void getAll(@ModelAttribute PlayerFilter filter,
                       @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        throw pending();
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

    @Operation(summary = "Get Neo4j player statistics (not implemented yet)")
    @GetMapping("/{id}/statistics")
    public void getStatistics(@PathVariable Long id) {
        throw pending();
    }

    @Operation(summary = "Create a Neo4j player (not implemented yet)")
    @PostMapping
    public void create(@Valid @RequestBody PlayerRequest request) {
        throw pending();
    }

    @Operation(summary = "Update a Neo4j player (not implemented yet)")
    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @Valid @RequestBody PlayerRequest request) {
        throw pending();
    }

    @Operation(summary = "Delete a Neo4j player (not implemented yet)")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        throw pending();
    }

    private ResponseStatusException pending() {
        return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Neo4j player operation has not been implemented yet.");
    }
}
