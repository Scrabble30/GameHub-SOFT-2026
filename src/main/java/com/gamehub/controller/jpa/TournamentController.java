package com.gamehub.controller.jpa;

import java.net.URI;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.MatchResponse;
import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.service.jpa.TournamentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/tournaments")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class TournamentController {

    private final TournamentService tournamentService;

    @Operation(summary = "Create a tournament")
    @PostMapping
    public ResponseEntity<TournamentResponse> createTournament(
            @RequestBody TournamentRequest request) {

        TournamentResponse response = tournamentService.createTournament(request);

        return ResponseEntity
                .created(URI.create("/api/mysql/tournaments/" + response.id()))
                .body(response);
    }

    @Operation(summary = "Get a tournament by ID")
    @GetMapping("/{id}")
    public TournamentResponse getTournamentById(@PathVariable Long id) {

        return tournamentService.getTournamentById(id);
    }

        @Operation(summary = "List tournaments", parameters = {
            @Parameter(name = "page", in = ParameterIn.QUERY, description = "Page number (starting at 0)",
                schema = @Schema(type = "integer", minimum = "0", defaultValue = "0")),
            @Parameter(name = "size", in = ParameterIn.QUERY, description = "Results per page (maximum 100)",
                schema = @Schema(type = "integer", minimum = "1", maximum = "100", defaultValue = "20"))
        })
    @GetMapping
    public Page<TournamentResponse> getAllTournaments(
            @ParameterObject @ModelAttribute TournamentFilter filter,
            @Parameter(hidden = true) @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return tournamentService.getAllTournaments(filter, pageable);
    }

    @Operation(summary = "Update a tournament")
    @PutMapping("/{id}")
    public TournamentResponse updateTournament(
            @PathVariable Long id, @Valid @RequestBody TournamentRequest request) {
        return tournamentService.updateTournament(id, request);
    }

    @Operation(summary = "Delete a tournament")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTournament(@PathVariable Long id) {
        tournamentService.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Register a team in a tournament")
    @PostMapping("/{id}/teams/{teamId}")
    public ResponseEntity<TournamentTeamResponse> registerTeam(
            @PathVariable Long id,
            @PathVariable Long teamId) {

        TournamentTeamResponse registration = tournamentService.registerTeam(id, teamId);

        return ResponseEntity.status(HttpStatus.CREATED).body(registration);
    }

    @Operation(summary = "Schedule a tournament match")
    @PostMapping("/{id}/matches")
    public ResponseEntity<MatchResponse> scheduleMatch(
            @PathVariable Long id,
            @RequestBody MatchRequest request) {

        MatchResponse match = tournamentService.scheduleMatch(id, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(match);
    }

    @Operation(summary = "Get tournament standings")
    @GetMapping("/{id}/standings")
    public ResponseEntity<List<TournamentStandingResponse>> getTournamentStandings(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                tournamentService.getTournamentStandings(id));
    }

}
