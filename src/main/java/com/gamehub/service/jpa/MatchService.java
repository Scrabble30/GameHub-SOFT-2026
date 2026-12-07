package com.gamehub.service.jpa;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.entity.jpa.Match;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;

    @Transactional(readOnly = true)
    public Page<MatchDetailsResponse> getAllMatches(Pageable pageable) {
        return matchRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public MatchDetailsResponse getMatchById(Long matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match with id " + matchId + " not found."));
        return toResponse(match);
    }

    private MatchDetailsResponse toResponse(Match match) {
        return new MatchDetailsResponse(
                match.getId(),
                match.getTournament().getId(),
                match.getTeamA().getId(),
                match.getTeamA().getName(),
                match.getTeamB().getId(),
                match.getTeamB().getName(),
                match.getFormat(),
                match.getStatus(),
                match.getWinnerTeam() == null ? null : match.getWinnerTeam().getId(),
                match.getScheduledAt(),
                match.getCreatedAt());
    }
}
