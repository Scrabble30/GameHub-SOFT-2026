package com.gamehub.mapper;

import org.springframework.stereotype.Component;

import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.entity.jpa.Tournament;

@Component
public class TournamentMapper {

    public Tournament toEntity(TournamentRequest request) {
        return Tournament.builder()
                .name(request.name())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();
    }

    public TournamentResponse toResponse(Tournament tournament) {
        return new TournamentResponse(
                tournament.getId(),
                tournament.getName(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getCreatedAt());
    }
}
