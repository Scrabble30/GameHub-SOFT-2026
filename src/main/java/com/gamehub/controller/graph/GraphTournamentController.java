package com.gamehub.controller.graph;

import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.MatchResponse;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import org.springframework.data.domain.Page;
import java.util.List;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.service.graph.GraphTournamentService;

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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/neo4j/tournaments")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphTournamentController {
    private final GraphTournamentService tournaments;

    public GraphTournamentController(GraphTournamentService tournaments) {
        this.tournaments = tournaments;
    }

    @Operation(summary = "List Neo4j tournaments")
    @GetMapping
    public Page<TournamentResponse> getAll(@ParameterObject @ModelAttribute TournamentFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return tournaments.getAll(filter, pageable);
    }

    @Operation(summary = "Get a Neo4j tournament by ID")
    @GetMapping("/{id}")
    public TournamentResponse getById(@PathVariable Long id) {
        return tournaments.getById(id);
    }

    @Operation(summary = "Create a Neo4j tournament")
    @PostMapping
    public ResponseEntity<TournamentResponse> create(@RequestBody TournamentRequest request) {
        TournamentResponse result = tournaments.create(request);
        return ResponseEntity.created(URI.create("/api/neo4j/tournaments/" + result.id())).body(result);
    }

    @Operation(summary = "Update a Neo4j tournament")
    @PutMapping("/{id}")
    public TournamentResponse update(@PathVariable Long id, @Valid @RequestBody TournamentRequest request) {
        return tournaments.update(id, request);
    }

    @Operation(summary = "Delete a Neo4j tournament")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tournaments.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Register a team in a Neo4j tournament")
    @PostMapping("/{id}/teams/{teamId}")
    public ResponseEntity<TournamentTeamResponse> registerTeam(@PathVariable Long id, @PathVariable Long teamId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tournaments.registerTeam(id, teamId));
    }

    @Operation(summary = "Schedule a Neo4j tournament match")
    @PostMapping("/{id}/matches")
    public ResponseEntity<MatchResponse> scheduleMatch(@PathVariable Long id, @RequestBody MatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tournaments.scheduleMatch(id, request));
    }

    @Operation(summary = "Get Neo4j tournament standings")
    @GetMapping("/{id}/standings")
    public List<TournamentStandingResponse> getStandings(@PathVariable Long id) {
        return tournaments.getStandings(id);
    }

}
