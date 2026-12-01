
package com.gamehub.service;

import java.util.List;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.entity.jpa.Match;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.MatchRepository;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.GameResultRequest;

@Service
public class MatchService {

    private final JdbcTemplate jdbcTemplate;
    private final MatchRepository matchRepository;

    public MatchService(JdbcTemplate jdbcTemplate, MatchRepository matchRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.matchRepository = matchRepository;
    }

    @Transactional(readOnly = true)
    public List<MatchDetailsResponse> getMatches() {
        return matchRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchDetailsResponse getMatch(Long matchId) {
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

    public void recordGameResult(Long matchId, GameResultRequest request) {

        jdbcTemplate.execute(
                (CallableStatementCreator) connection -> {
                    var statement = connection.prepareCall(
                            "{CALL sp_record_game_result(?, ?, ?, ?, ?)}"
                    );

                    statement.setLong(1, matchId);
                    statement.setInt(2, request.gameNumber());
                    statement.setLong(3, request.winnerTeamId());
                    statement.setObject(4, request.startedAt());
                    statement.setObject(5, request.endedAt());

                    return statement;
                },
                (CallableStatementCallback<Void>) statement -> {
                    statement.execute();
                    return null;
                }
        );
    }

}
