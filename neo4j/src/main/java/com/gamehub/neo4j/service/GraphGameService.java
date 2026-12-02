package com.gamehub.neo4j.service;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.PlayerGameItemResponse;
import com.gamehub.dto.PlayerGameStatsResponse;
import com.gamehub.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GraphGameService {
    private final GraphGameRepository games;
    public GraphGameService(GraphGameRepository games) { this.games = games; }

    public PlayerGameStatsResponse getStats(long gameId, long playerId) {
        return games.findStats(gameId, playerId).orElseThrow(() -> new ResourceNotFoundException(
            "Statistics for player " + playerId + " in game " + gameId + " not found."));
    }

    public List<PlayerGameItemResponse> getItems(long gameId, long playerId) {
        getStats(gameId, playerId);
        return games.findItems(gameId, playerId);
    }
}
