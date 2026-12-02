package com.gamehub.neo4j.controller;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import java.net.URI;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/neo4j/teams")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphTeamEndpoints {
    private final GraphTeamService teams;

    public GraphTeamEndpoints(GraphTeamService teams) {
        this.teams = teams;
    }

    @Operation(summary = "List Neo4j teams")
    @GetMapping
    public Page<TeamDto> getAll(@ParameterObject @ModelAttribute TeamFilter filter,
                       @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return teams.getAll(filter, pageable);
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

    @Operation(summary = "Add a player to a Neo4j team")
    @PostMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<TeamPlayerHistory.Membership> addPlayer(@PathVariable Long teamId, @PathVariable Long playerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teams.addPlayer(teamId, playerId));
    }

    @Operation(summary = "Create a Neo4j team")
    @PostMapping
    public ResponseEntity<TeamDto> create(@Valid @RequestBody TeamRequestDto request) {
        TeamDto team = teams.create(request);
        return ResponseEntity.created(URI.create("/api/neo4j/teams/" + team.id())).body(team);
    }

    @Operation(summary = "Update a Neo4j team")
    @PutMapping("/{id}")
    public TeamDto update(@PathVariable Long id, @Valid @RequestBody TeamRequestDto request) {
        return teams.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j team")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        teams.delete(id);
        return ResponseEntity.noContent().build();
    }

}
