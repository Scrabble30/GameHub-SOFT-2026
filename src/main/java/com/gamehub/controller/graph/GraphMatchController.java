package com.gamehub.controller.graph;

import com.gamehub.dto.GameResultRequest;
import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.service.graph.GraphMatchService;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/neo4j/matches")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphMatchController {
    private final GraphMatchService matches;
    public GraphMatchController(GraphMatchService matches) {
        this.matches = matches;
    }

    @Operation(summary = "List Neo4j matches")
    @GetMapping
    public List<MatchDetailsResponse> getAll() {
        return matches.getAll();
    }

    @Operation(summary = "Get a Neo4j match by ID")
    @GetMapping("/{id}")
    public MatchDetailsResponse getById(@PathVariable Long id) {
        return matches.getById(id);
    }

    @Operation(summary = "Record a Neo4j game result")
    @PostMapping("/{id}/games/results")
    public ResponseEntity<Void> recordGameResult(@PathVariable Long id, @RequestBody GameResultRequest request) {
        matches.recordGameResult(id, request);
        return ResponseEntity.noContent().build();
    }

}
