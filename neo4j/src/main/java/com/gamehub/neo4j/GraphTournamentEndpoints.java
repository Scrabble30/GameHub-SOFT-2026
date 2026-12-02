package com.gamehub.neo4j;

import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import org.springframework.data.domain.Page;
import java.util.List;
import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/graph/tournaments")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphTournamentEndpoints {
    private final GraphTournamentService tournaments;
    public GraphTournamentEndpoints(GraphTournamentService tournaments) { this.tournaments = tournaments; }

    @Operation(summary = "List Neo4j tournaments")
    @GetMapping
    public Page<TournamentResponse> getAll(@ModelAttribute TournamentFilter filter,
                       @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return tournaments.getAll(filter, pageable);
    }

    @Operation(summary = "Get a Neo4j tournament by ID")
    @GetMapping("/{id}")
    public TournamentResponse getById(@PathVariable Long id) {
        return tournaments.getById(id);
    }

    @Operation(summary = "Create a Neo4j tournament (not implemented yet)")
    @PostMapping
    public void create(@RequestBody TournamentRequest request) {
        throw pending();
    }

    @Operation(summary = "Update a Neo4j tournament (not implemented yet)")
    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @Valid @RequestBody TournamentRequest request) {
        throw pending();
    }

    @Operation(summary = "Delete a Neo4j tournament (not implemented yet)")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        throw pending();
    }

    @Operation(summary = "Register a team in a Neo4j tournament (not implemented yet)")
    @PostMapping("/{id}/teams/{teamId}")
    public void registerTeam(@PathVariable Long id, @PathVariable Long teamId) {
        throw pending();
    }

    @Operation(summary = "Schedule a Neo4j tournament match (not implemented yet)")
    @PostMapping("/{id}/matches")
    public void scheduleMatch(@PathVariable Long id, @RequestBody MatchRequest request) {
        throw pending();
    }

    @Operation(summary = "Get Neo4j tournament standings")
    @GetMapping("/{id}/standings")
    public List<TournamentStandingResponse> getStandings(@PathVariable Long id) {
        return tournaments.getStandings(id);
    }

    private ResponseStatusException pending() {
        return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Neo4j tournament operation has not been implemented yet.");
    }
}
