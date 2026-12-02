package com.gamehub.neo4j.service;

import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.neo4j.repository.GraphPlayerRepository;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerStatisticsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    public Page<PlayerResponse> getAll(PlayerFilter filter, Pageable pageable) {
        return players.findAll(filter, pageable);
    }
    public PlayerResponse create(PlayerRequest request) {
        return players.create(request.nickname());
    }
    public PlayerResponse update(long id, PlayerRequest request) {
        return players.update(id, request.nickname());
    }
    public void delete(long id) {
        players.delete(id);
    }
    public PlayerStatisticsResponse getStatistics(long id) {
        getById(id);
        return players.findStatistics(id).orElseThrow(() -> new ResourceNotFoundException("No statistics available for player with id " + id + "."));
    }

    public PlayerTeamHistory getTeamHistory(long id) {
        return players.findTeamHistory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player " + id + " was not found in Neo4j."));
    }
}
