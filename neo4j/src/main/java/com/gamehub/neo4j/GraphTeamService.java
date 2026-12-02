package com.gamehub.neo4j;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamPlayerHistory;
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

    public TeamPlayerHistory getPlayerHistory(long id) {
        return teams.findPlayerHistory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team with id " + id + " not found."));
    }
}
