
package com.gamehub.controller.mongodbcontroller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.GameResultRequest;
import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.service.MongoMatchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/mongodb/matches")
@Tag(name = "MongoDB", description = "GameHub resources stored in the MongoDB database")
public class MongoMatchController {

    private final MongoMatchService matchService;

    public MongoMatchController(MongoMatchService matchService) {
        this.matchService = matchService;
    }

    // List all MongoDB matches.
    @Operation(summary = "List MongoDB matches")
    @GetMapping
    public List<MatchDetailsResponse> getMatches() {
        return matchService.getMatches();
    }

    // Retrieve one match by ID.
    @Operation(summary = "Get a MongoDB match by ID")
    @GetMapping("/{id}")
    public MatchDetailsResponse getMatch(@PathVariable Long id) {
        return matchService.getMatch(id);
    }

    // Record a game result.
    @Operation(summary = "Record a game result in MongoDB")
    @PostMapping("/{id}/games/results")
    public ResponseEntity<Void> recordGameResult(
            @PathVariable Long id,
            @RequestBody GameResultRequest request) {

        matchService.recordGameResult(id, request);

        return ResponseEntity.noContent().build();
    }
}
