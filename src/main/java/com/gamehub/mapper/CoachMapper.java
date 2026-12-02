package com.gamehub.mapper;

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.entity.jpa.Coach;

import org.springframework.stereotype.Component;

@Component
public class CoachMapper {

    // Turn the incoming data into a new entity.
    public Coach toEntity(CoachRequest request) {
        return new Coach(
                request.name(),
                request.nickname(),
                request.nationality());
    }

    // Return only the fields included in the API response.
    public CoachResponse toResponse(Coach coach) {
        return new CoachResponse(
                coach.getId(),
                coach.getName(),
                coach.getNickname(),
                coach.getNationality());
    }
}
