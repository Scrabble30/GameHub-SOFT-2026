package com.gamehub.service.jpa;

import java.util.ArrayList;
import java.util.Comparator;

import com.gamehub.entity.jpa.Game;
import com.gamehub.entity.jpa.Team;
import com.gamehub.entity.jpa.MatchStatusHistory;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.repository.jpa.GameRepository;
import com.gamehub.repository.jpa.MatchStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.entity.jpa.Match;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.MatchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.GameResultRequest;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final GameRepository gameRepository;
    private final MatchStatusHistoryRepository history;

    @Transactional(readOnly = true)
    public Page<MatchDetailsResponse> getMatches(Pageable pageable) {
        return matchRepository.findAll(pageable).map(this::toResponse);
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

    @Transactional
    public void recordGameResult(Long matchId, GameResultRequest request) {
        Match match = matchRepository.lockById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found."));
        if (match.getStatus() == MatchStatus.CANCELLED) {
            throw new BusinessValidationException("Cannot record a result for a cancelled match.");
        }
        if (request.startedAt() == null || request.endedAt() == null || request.endedAt().isBefore(request.startedAt())) {
            throw new BusinessValidationException("Provide valid game start and end times.");
        }

        Team winner = match.participatingTeam(request.winnerTeamId());
        int maxGames = match.getFormat().maxGames();
        Integer number = request.gameNumber();
        if (number == null || number < 1 || number > maxGames) {
            throw new BusinessValidationException("Game number is outside this match format.");
        }

        var games = gameRepository.findByMatch_IdOrderByGameNumber(matchId);
        Game game = games.stream().filter(existing -> number.equals(existing.getGameNumber()))
                .findFirst().orElse(null);
        if (game == null) {
            game = new Game(match, number, winner, request.startedAt(), request.endedAt(), null);
            games.add(game);
            games.sort(Comparator.comparing(Game::getGameNumber));
        } else {
            game.correctResult(winner, request.startedAt(), request.endedAt());
        }

        var winners = new ArrayList<Long>();
        for (Game recorded : games) {
            if (recorded.getGameNumber() != winners.size() + 1 || recorded.getWinnerTeam() == null) {
                throw new BusinessValidationException("Record completed games in order, starting at 1.");
            }
            winners.add(recorded.getWinnerTeam().getId());
        }
        Long seriesWinner = SeriesResult.winner(match.getFormat(), match.getTeamA().getId(),
                match.getTeamB().getId(), winners);
        gameRepository.save(game);
        MatchStatus oldStatus = match.getStatus();
        match.finishOrContinue(seriesWinner == null ? null : match.participatingTeam(seriesWinner));
        if (match.getStatus() != oldStatus) {
            history.save(new MatchStatusHistory(match, oldStatus, match.getStatus()));
        }
    }
}
