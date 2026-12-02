package com.gamehub.neo4j;

import com.gamehub.dto.GameResultRequest;
import com.gamehub.dto.MatchDetailsResponse;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/graph/matches")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphMatchEndpoints {
    private final GraphMatchService matches;
    public GraphMatchEndpoints(GraphMatchService matches) { this.matches = matches; }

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

    @Operation(summary = "Record a Neo4j game result (not implemented yet)")
    @PostMapping("/{id}/games/results")
    public void recordGameResult(@PathVariable Long id, @RequestBody GameResultRequest request) {
        throw pending();
    }

    private ResponseStatusException pending() {
        return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Neo4j match operation has not been implemented yet.");
    }
}
