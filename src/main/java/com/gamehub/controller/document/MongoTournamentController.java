
package com.gamehub.controller.document;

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
import com.gamehub.service.document.MongoTournamentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/mongodb/tournaments")
@Tag(name = "MongoDB", description = "GameHub resources stored in the MongoDB database")
public class MongoTournamentController {

    private final MongoTournamentService tournamentService;

    public MongoTournamentController(
            MongoTournamentService tournamentService
    ) {
        this.tournamentService = tournamentService;
    }

    // Create a tournament.
    @Operation(summary = "Create a MongoDB tournament")
    @PostMapping
    public ResponseEntity<TournamentResponse> createTournament(
            @Valid @RequestBody TournamentRequest request) {

        TournamentResponse response =
                tournamentService.createTournament(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/mongodb/tournaments/" + response.id()
                ))
                .body(response);
    }

    // Retrieve one tournament by ID.
    @Operation(summary = "Get a MongoDB tournament by ID")
    @GetMapping("/{id}")
    public TournamentResponse getTournamentById(
            @PathVariable Long id) {

        return tournamentService.getTournamentById(id);
    }

    // List tournaments with filtering and pagination.
    @Operation(summary = "List MongoDB tournaments")
    @GetMapping
    public Page<TournamentResponse> getAllTournaments(
            @ParameterObject @ModelAttribute TournamentFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return tournamentService.getAllTournaments(filter, pageable);
    }

    // Update an existing tournament.
    @Operation(summary = "Update a MongoDB tournament")
    @PutMapping("/{id}")
    public TournamentResponse updateTournament(
            @PathVariable Long id,
            @Valid @RequestBody TournamentRequest request) {

        return tournamentService.updateTournament(id, request);
    }

    // Delete a tournament.
    @Operation(summary = "Delete a MongoDB tournament")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTournament(
            @PathVariable Long id) {

        tournamentService.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Register a team in a MongoDB tournament")
@PostMapping("/{id}/teams/{teamId}")
public ResponseEntity<TournamentTeamResponse> registerTeam(
        @PathVariable Long id,
        @PathVariable Long teamId) {

    TournamentTeamResponse registration =
            tournamentService.registerTeam(id, teamId);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(registration);
}


@Operation(summary = "Schedule a match in a MongoDB tournament")
@PostMapping("/{id}/matches")
public ResponseEntity<MatchResponse> scheduleMatch(
        @PathVariable Long id,
        @Valid @RequestBody MatchRequest request) {

    MatchResponse response =
            tournamentService.scheduleMatch(id, request);

    return ResponseEntity
            .created(URI.create(
                    "/api/mongodb/matches/" + response.id()
            ))
            .body(response);
}

@Operation(summary = "Get MongoDB tournament standings")
@GetMapping("/{id}/standings")
public List<TournamentStandingResponse> getTournamentStandings(
        @PathVariable Long id) {

    return tournamentService.getTournamentStandings(id);
}

}
