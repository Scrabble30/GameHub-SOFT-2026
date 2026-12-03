package com.gamehub.controller.graph;

import com.gamehub.repository.graph.GraphAiRepository;
import com.gamehub.service.graph.GraphAiService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/neo4j/ai")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphAiController {
    private final GraphAiService analyses;
    public GraphAiController(GraphAiService analyses) {
        this.analyses = analyses;
    }

    @Operation(summary = "Get a saved Neo4j player analysis")
    @GetMapping("/{playerId}/{teamId}")
    public GraphAiRepository.SavedAnalysis getAnalysis(@PathVariable Long playerId, @PathVariable Long teamId) {
        return analyses.getAnalysis(playerId, teamId);
    }
}
