package com.gamehub.controller.jpa;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import com.gamehub.service.jpa.MembershipService;
import com.gamehub.service.jpa.TeamStatisticsService;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.service.jpa.TeamService;

import jakarta.validation.Valid;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/mysql/teams")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class TeamController {
    private final TeamService teamService;

    private final MembershipService memberships;
    private final TeamStatisticsService statistics;

    @GetMapping("/{id}/win-rates")
    public TeamStatisticsService.TeamWinRates winRates(@PathVariable Long id) {
        return statistics.getTeamWinRates(id);
    }

    public record Period(@NotNull LocalDateTime joinedAt, LocalDateTime leftAt) {}

    @PutMapping("/{teamId}/players/{playerId}/membership")
    public ResponseEntity<Void> savePlayerPeriod(@PathVariable Long teamId, @PathVariable Long playerId,
                                                 @Valid @RequestBody Period period) {
        memberships.savePlayer(teamId, playerId, period.joinedAt(), period.leftAt());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{teamId}/coaches/{coachId}/membership")
    public ResponseEntity<Void> saveCoachPeriod(@PathVariable Long teamId, @PathVariable Long coachId,
                                                @Valid @RequestBody Period period) {
        memberships.saveCoach(teamId, coachId, period.joinedAt(), period.leftAt());
        return ResponseEntity.noContent().build();
    }

    // Return a filtered, sorted page of teams.
    @Operation(summary = "List teams")
    @GetMapping
    public Page<TeamDto> getAllTeams(
            @ParameterObject @ModelAttribute TeamFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return teamService.getAll(filter, pageable);
    }

    // Return a single team by its ID.
    @Operation(summary = "Get a team by ID")
    @GetMapping("/{id}")
    public TeamDto getTeamById(@PathVariable Long id) {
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
    public ResponseEntity<TeamDto> createTeam(@Valid @RequestBody TeamRequestDto dto) {
        TeamDto team = teamService.create(dto);
        return ResponseEntity.created(URI.create("/api/mysql/teams/" + team.id())).body(team);
    }

    // Replace the team's editable fields.
    @Operation(summary = "Update a team")
    @PutMapping("/{id}")
    public TeamDto updateTeam(@PathVariable Long id, @Valid @RequestBody TeamRequestDto dto) {
        return teamService.update(id, dto);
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
