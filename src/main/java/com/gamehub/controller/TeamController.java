package com.gamehub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import com.gamehub.service.MembershipService;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.TeamResponse;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamRequest;
import com.gamehub.service.TeamService;

import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/teams")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class TeamController {
    private final TeamService teamService;

    private final MembershipService membershipService;

    public record Period(@NotNull LocalDateTime joinedAt, LocalDateTime leftAt) {
    }

    @PutMapping("/{teamId}/players/{playerId}/membership")
    public ResponseEntity<Void> savePlayerPeriod(@PathVariable Long teamId, @PathVariable Long playerId,
            @Valid @RequestBody Period period) {
        membershipService.savePlayer(teamId, playerId, period.joinedAt(), period.leftAt());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{teamId}/players/{playerId}/membership")
    public ResponseEntity<Void> deletePlayerPeriod(@PathVariable Long teamId, @PathVariable Long playerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime joinedAt) {
        membershipService.deletePlayerPeriod(teamId, playerId, joinedAt);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{teamId}/coaches/{coachId}/membership")
    public ResponseEntity<Void> saveCoachPeriod(@PathVariable Long teamId, @PathVariable Long coachId,
            @Valid @RequestBody Period period) {
        membershipService.saveCoach(teamId, coachId, period.joinedAt(), period.leftAt());
        return ResponseEntity.noContent().build();
    }

    // Return a filtered, sorted page of teams.
    @Operation(summary = "List teams")
    @GetMapping
    public Page<TeamResponse> getAllTeams(
            @ParameterObject @ModelAttribute TeamFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return teamService.getAll(filter, pageable);
    }

    // Return a single team by its ID.
    @Operation(summary = "Get a team by ID")
    @GetMapping("/{id}")
    public TeamResponse getTeamById(@PathVariable Long id) {
        return teamService.getById(id);
    }

    @Operation(summary = "List a team's players")
    @GetMapping("/{id}/players")
    public TeamPlayerHistory getTeamPlayers(@PathVariable Long id) {
        return teamService.getPlayerHistory(id);
    }

    @Operation(summary = "Add a player to a team")
    @PostMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<TeamPlayerHistory.Membership> addPlayer(
            @PathVariable Long teamId, @PathVariable Long playerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.addPlayer(teamId, playerId));
    }

    // Create a team and return its new URL.
    @Operation(summary = "Create a team")
    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(@Valid @RequestBody TeamRequest request) {
        TeamResponse team = teamService.create(request);
        return ResponseEntity.created(URI.create("/api/mysql/teams/" + team.id())).body(team);
    }

    // Replace the team's editable fields.
    @Operation(summary = "Update a team")
    @PutMapping("/{id}")
    public TeamResponse updateTeam(@PathVariable Long id, @Valid @RequestBody TeamRequest request) {
        return teamService.update(id, request);
    }

    // Delete a team and return an empty response.
    @Operation(summary = "Delete a team")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        teamService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Return the first validation error as a clear 400 response.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidInput(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid team data");
        problem.setDetail(ex.getBindingResult().getFieldErrors().stream()
                .findFirst().map(error -> error.getDefaultMessage()).orElse("Invalid input."));
        return problem;
    }
}
