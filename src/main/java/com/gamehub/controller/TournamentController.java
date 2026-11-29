package com.gamehub.controller;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
import com.gamehub.service.TournamentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentService tournamentService;

    @PostMapping
    public ResponseEntity<TournamentResponse> createTournament(
            @RequestBody TournamentRequest request) {

        TournamentResponse response = tournamentService.createTournament(request);

        return ResponseEntity
                .created(URI.create("/api/tournaments/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public TournamentResponse getTournamentById(@PathVariable Long id) {

        return tournamentService.getTournamentById(id);
    }

    @GetMapping
    public Page<TournamentResponse> getAllTournaments(
            @ModelAttribute TournamentFilter filter,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return tournamentService.getAllTournaments(filter, pageable);
    }

    @PostMapping("/{id}/teams/{teamId}")
    public ResponseEntity<TournamentTeamResponse> registerTeam(
            @PathVariable Long id,
            @PathVariable Long teamId) {

        TournamentTeamResponse registration = tournamentService.registerTeam(id, teamId);

        return ResponseEntity.status(HttpStatus.CREATED).body(registration);
    }

    @PostMapping("/{id}/matches")
    public ResponseEntity<MatchResponse> scheduleMatch(
            @PathVariable Long id,
            @RequestBody MatchRequest request) {

        MatchResponse match = tournamentService.scheduleMatch(id, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(match);
    }

    @GetMapping("/{id}/standings")
    public ResponseEntity<List<TournamentStandingResponse>> getTournamentStandings(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                tournamentService.getTournamentStandings(id));
    }

}
