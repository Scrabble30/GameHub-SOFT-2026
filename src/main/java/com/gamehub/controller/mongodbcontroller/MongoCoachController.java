
package com.gamehub.controller.mongodbcontroller;

import java.net.URI;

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
import com.gamehub.service.MongoCoachService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/mongodb/coaches")
@Tag(
        name = "MongoDB",
        description = "GameHub resources stored in the MongoDB database"
)
public class MongoCoachController {

    private final MongoCoachService coachService;

    public MongoCoachController(MongoCoachService coachService) {
        this.coachService = coachService;
    }

    // Create a coach.
    @Operation(summary = "Create a MongoDB coach")
    @PostMapping
    public ResponseEntity<CoachResponse> createCoach(
            @Valid @RequestBody CoachRequest request) {

        CoachResponse coach = coachService.createCoach(request);

        return ResponseEntity
                .created(URI.create("/api/mongodb/coaches/" + coach.id()))
                .body(coach);
    }

    // Retrieve a coach by ID.
    @Operation(summary = "Get a MongoDB coach by ID")
    @GetMapping("/{id}")
    public ResponseEntity<CoachResponse> getCoachById(
            @PathVariable Long id) {

        return ResponseEntity.ok(coachService.getCoachById(id));
    }

    // List coaches with pagination.
    @Operation(summary = "List MongoDB coaches")
    @GetMapping
    public ResponseEntity<Page<CoachResponse>> getAllCoaches(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return ResponseEntity.ok(coachService.getAllCoaches(pageable));
    }

    // Update an existing coach.
    @Operation(summary = "Update a MongoDB coach")
    @PutMapping("/{id}")
    public ResponseEntity<CoachResponse> updateCoach(
            @PathVariable Long id,
            @Valid @RequestBody CoachRequest request) {

        return ResponseEntity.ok(
                coachService.updateCoach(id, request)
        );
    }

    // Delete a coach.
    @Operation(summary = "Delete a MongoDB coach")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoach(@PathVariable Long id) {

        coachService.deleteCoach(id);

        return ResponseEntity.noContent().build();
    }
}
