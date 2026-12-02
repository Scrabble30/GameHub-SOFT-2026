package com.gamehub.neo4j;

import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/graph/teams")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphTeamEndpoints {
    private final GraphTeamService teams;

    public GraphTeamEndpoints(GraphTeamService teams) {
        this.teams = teams;
    }

    @Operation(summary = "List Neo4j teams (not implemented yet)")
    @GetMapping
    public void getAll(@ParameterObject @ModelAttribute TeamFilter filter,
                       @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        throw pending();
    }

    @Operation(summary = "Get a Neo4j team by ID")
    @GetMapping("/{id}")
    public TeamDto getById(@PathVariable Long id) {
        return teams.getById(id);
    }

    @Operation(summary = "Get a Neo4j team's player history")
    @GetMapping("/{id}/players")
    public TeamPlayerHistory getPlayers(@PathVariable Long id) {
        return teams.getPlayerHistory(id);
    }

    @Operation(summary = "Add a player to a Neo4j team (not implemented yet)")
    @PostMapping("/{teamId}/players/{playerId}")
    public void addPlayer(@PathVariable Long teamId, @PathVariable Long playerId) {
        throw pending();
    }

    @Operation(summary = "Create a Neo4j team (not implemented yet)")
    @PostMapping
    public void create(@Valid @RequestBody TeamRequestDto request) {
        throw pending();
    }

    @Operation(summary = "Update a Neo4j team (not implemented yet)")
    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @Valid @RequestBody TeamRequestDto request) {
        throw pending();
    }

    @Operation(summary = "Delete a Neo4j team (not implemented yet)")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        throw pending();
    }

    private ResponseStatusException pending() {
        return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Neo4j team operation has not been implemented yet.");
    }
}
