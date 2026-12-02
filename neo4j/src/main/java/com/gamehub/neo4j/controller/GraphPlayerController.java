package com.gamehub.neo4j.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.neo4j.service.GraphPlayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/neo4j/players")
@Tag(name = "Neo4j", description = "Player and team relationship data stored in Neo4j")
public class GraphPlayerController {
    private final GraphPlayerService players;

    public GraphPlayerController(GraphPlayerService players) {
        this.players = players;
    }

    @Operation(summary = "Get a player's team history from Neo4j")
    @GetMapping("/{id}/teams")
    public PlayerTeamHistory getTeams(@PathVariable long id) {
        return players.getTeamHistory(id);
    }
}
