package com.gamehub.controller.document;

import java.net.URI;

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
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.service.document.MongoTeamService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/mongodb/teams")
@Tag(name = "MongoDB", description = "GameHub resources stored in the MongoDB database")
public class MongoTeamController {

    private final MongoTeamService teamService;

    public MongoTeamController(MongoTeamService teamService) {
        this.teamService = teamService;
    }

    // Return a filtered, sorted page of teams.
    @Operation(summary = "List MongoDB teams")
    @GetMapping
    public Page<TeamDto> getAllTeams(
            @ParameterObject @ModelAttribute TeamFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return teamService.getAll(filter, pageable);
    }

    // Return a single team by its ID.
    @Operation(summary = "Get a MongoDB team by ID")
    @GetMapping("/{id}")
    public TeamDto getTeamById(@PathVariable Long id) {
        return teamService.getById(id);
    }

    // Create a team.
    @Operation(summary = "Create a MongoDB team")
    @PostMapping
    public ResponseEntity<TeamDto> createTeam(
            @Valid @RequestBody TeamRequestDto dto) {

        TeamDto team = teamService.create(dto);

        return ResponseEntity
                .created(URI.create("/api/mongodb/teams/" + team.id()))
                .body(team);
    }

    // Update an existing team.
    @Operation(summary = "Update a MongoDB team")
    @PutMapping("/{id}")
    public TeamDto updateTeam(
            @PathVariable Long id,
            @Valid @RequestBody TeamRequestDto dto) {
        return teamService.update(id, dto);
    }

    // Delete a team.
    @Operation(summary = "Delete a MongoDB team")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        teamService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Return validation errors as a clear 400 response.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidInput(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid team data");
        problem.setDetail(
                ex.getBindingResult().getFieldErrors().stream()
                        .findFirst()
                        .map(error -> error.getDefaultMessage())
                        .orElse("Invalid input.")
        );
        return problem;
    }
}
