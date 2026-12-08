package com.gamehub.mapper;

import com.gamehub.dto.TeamResponse;
import com.gamehub.dto.TeamRequest;
import com.gamehub.entity.Team;

import org.springframework.stereotype.Component;

@Component
public class TeamMapper {
    // Turn the incoming data into a new entity.
    public Team toEntity(TeamRequest request) {
        return new Team(request.name().trim(), request.shortName());
    }

    // Return only the fields included in the API response.
    public TeamResponse toDto(Team team) {
        return new TeamResponse(team.getId(), team.getName(), team.getShortName(), team.getCreatedAt());
    }
}
