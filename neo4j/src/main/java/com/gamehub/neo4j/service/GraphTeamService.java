package com.gamehub.neo4j.service;

import com.gamehub.neo4j.repository.GraphTeamRepository;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.gamehub.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GraphTeamService {
    private final GraphTeamRepository teams;

    public GraphTeamService(GraphTeamRepository teams) {
        this.teams = teams;
    }

    public TeamDto getById(long id) {
        return teams.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team with id " + id + " not found."));
    }

    public Page<TeamDto> getAll(TeamFilter filter, Pageable pageable) {
        return teams.findAll(filter, pageable);
    }
    public TeamDto create(TeamRequestDto request) {
        return teams.create(request);
    }
    public TeamDto update(long id, TeamRequestDto request) {
        return teams.update(id, request);
    }
    public void delete(long id) {
        teams.delete(id);
    }
    public TeamPlayerHistory.Membership addPlayer(long teamId, long playerId) {
        return teams.addPlayer(teamId, playerId);
    }

    public TeamPlayerHistory getPlayerHistory(long id) {
        return teams.findPlayerHistory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team with id " + id + " not found."));
    }
}
