package com.gamehub.neo4j.controller;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.PlayerGameItemResponse;
import com.gamehub.dto.PlayerGameStatsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/neo4j/games")
@Tag(name = "Neo4j", description = "GameHub resources stored in Neo4j")
public class GraphGameEndpoints {
    private final GraphGameService games;
    public GraphGameEndpoints(GraphGameService games) { this.games = games; }

    @Operation(summary = "Get Neo4j player statistics for a game")
    @GetMapping("/{gameId}/players/{playerId}/stats")
    public PlayerGameStatsResponse getPlayerStats(@PathVariable Long gameId, @PathVariable Long playerId) {
        return games.getStats(gameId, playerId);
    }

    @Operation(summary = "Get Neo4j player items for a game")
    @GetMapping("/{gameId}/players/{playerId}/items")
    public List<PlayerGameItemResponse> getPlayerItems(@PathVariable Long gameId, @PathVariable Long playerId) {
        return games.getItems(gameId, playerId);
    }
}
