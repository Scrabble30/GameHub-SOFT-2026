
package com.gamehub.controller.mongodbcontroller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.service.MongoTournamentService;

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
}
