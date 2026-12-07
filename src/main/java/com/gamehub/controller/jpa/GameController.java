package com.gamehub.controller.jpa;

import java.util.List;

import com.gamehub.dto.PlayerGameItemResponse;
import com.gamehub.dto.PlayerGameStatsResponse;
import com.gamehub.service.jpa.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mysql/games")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @Operation(summary = "Get a player's stats for a game")
    @GetMapping("/{gameId}/players/{playerId}/stats")
    public PlayerGameStatsResponse getPlayerStats(
            @PathVariable Long gameId, @PathVariable Long playerId) {
        return gameService.getPlayerStats(gameId, playerId);
    }

    @Operation(summary = "Get a player's items for a game")
    @GetMapping("/{gameId}/players/{playerId}/items")
    public List<PlayerGameItemResponse> getPlayerItems(
            @PathVariable Long gameId, @PathVariable Long playerId) {
        return gameService.getPlayerItems(gameId, playerId);
    }
}
