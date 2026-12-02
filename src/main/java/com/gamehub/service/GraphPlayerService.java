package com.gamehub.service;

import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.neo4j.GraphPlayerRepository;
import com.gamehub.dto.PlayerResponse;

import org.springframework.stereotype.Service;

@Service
public class GraphPlayerService {
    private final GraphPlayerRepository players;

    public GraphPlayerService(GraphPlayerRepository players) {
        this.players = players;
    }

    public PlayerResponse getById(long id) {
        return players.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player with id " + id + " not found."));
    }

    public PlayerResponse getByNickname(String nickname) {
        return players.findByNickname(nickname.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + nickname.trim()));
    }

    public PlayerTeamHistory getTeamHistory(long id) {
        return players.findTeamHistory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player " + id + " was not found in Neo4j."));
    }
}
