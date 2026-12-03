package com.gamehub.controller.jpa;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.service.jpa.CoachService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/coaches")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class CoachController {

    private final CoachService coachService;

    @Operation(summary = "Create a coach")
    @PostMapping
    public ResponseEntity<CoachResponse> createCoach(
            @Valid @RequestBody CoachRequest request) {

        CoachResponse response = coachService.createCoach(request);

        return ResponseEntity
                .created(URI.create("/api/mysql/coaches/" + response.id()))
                .body(response);
    }

    @Operation(summary = "Get a coach by ID")
    @GetMapping("/{id}")
    public CoachResponse getCoachById(@PathVariable Long id) {
        return coachService.getCoachById(id);
    }

    @Operation(summary = "List coaches")
    @GetMapping
    public Page<CoachResponse> getAllCoaches(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return coachService.getAllCoaches(pageable);
    }

    @Operation(summary = "Update a coach")
    @PutMapping("/{id}")
    public CoachResponse updateCoach(
            @PathVariable Long id, @Valid @RequestBody CoachRequest request) {
        return coachService.updateCoach(id, request);
    }

    @Operation(summary = "Delete a coach")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoach(@PathVariable Long id) {
        coachService.deleteCoach(id);
        return ResponseEntity.noContent().build();
    }
}
