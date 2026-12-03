
package com.gamehub.service.document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.gamehub.dto.GameResultRequest;
import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.entity.document.TeamDocument;
import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.MatchDocumentRepository;
import com.gamehub.repository.document.TeamDocumentRepository;

@Service
public class MongoMatchService {

    private final MatchDocumentRepository matchRepository;
    private final TeamDocumentRepository teamRepository;
    private final MongoIdSequenceService sequenceService;

    public MongoMatchService(
            MatchDocumentRepository matchRepository,
            TeamDocumentRepository teamRepository,
            MongoIdSequenceService sequenceService
    ) {
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.sequenceService = sequenceService;
    }

    // Retrieve all matches, ordered by ID.
    public List<MatchDetailsResponse> getMatches() {
        return matchRepository.findAll(
                        Sort.by(Sort.Direction.ASC, "id")
                ).stream()
                .map(this::toResponse)
                .toList();
    }

    // Retrieve one match by ID.
    public MatchDetailsResponse getMatch(Long id) {
        return toResponse(findById(id));
    }

    // Record or update an individual game result.
    public void recordGameResult(
            Long matchId,
            GameResultRequest request
    ) {
        MatchDocument match = findById(matchId);

        if (request == null
                || request.gameNumber() == null
                || request.winnerTeamId() == null) {
            throw new BusinessValidationException(
                    "Game number and winner must be provided."
            );
        }

        // A cancelled match cannot receive results.
        if (MatchStatus.CANCELLED.name().equals(match.getStatus())) {
            throw new BusinessValidationException(
                    "Cannot record results for a cancelled match."
            );
        }

        // The winner must be one of the participating teams.
        if (!request.winnerTeamId().equals(match.getTeamAId())
                && !request.winnerTeamId().equals(match.getTeamBId())) {
            throw new BusinessValidationException(
                    "The winner must participate in the match."
            );
        }

        // Validate the game format.
        MatchFormat format = MatchFormat.valueOf(match.getFormat());

        int maxGames = switch (format) {
            case BO1 -> 1;
            case BO3 -> 3;
            case BO5 -> 5;
        };

        int requiredWins = (maxGames + 1) / 2;

        if (request.gameNumber() < 1
                || request.gameNumber() > maxGames) {
            throw new BusinessValidationException(
                    "Game number is invalid for this match format."
            );
        }

        // Validate game timestamps.
        if (request.startedAt() == null
                || request.endedAt() == null
                || request.endedAt().isBefore(request.startedAt())) {
            throw new BusinessValidationException(
                    "Provide valid game start and end times."
            );
        }

        List<MatchDocument.Game> games = match.getGames() == null
                ? new ArrayList<>()
                : new ArrayList<>(match.getGames());

        // Collect the existing game results by game number.
        // This also allows an existing result to be corrected.
        Map<Integer, Long> winnersByGame = new TreeMap<>();

        for (MatchDocument.Game existingGame : games) {

            if (existingGame.getGameNumber() == null
                    || existingGame.getGameNumber() < 1) {
                throw new BusinessValidationException(
                        "An existing game has an invalid game number."
                );
            }

            Integer gameNumber = existingGame.getGameNumber();

            if (winnersByGame.containsKey(gameNumber)) {
                throw new BusinessValidationException(
                        "Duplicate game numbers exist in this match."
                );
            }

            winnersByGame.put(
                    gameNumber,
                    existingGame.getWinnerTeamId()
            );
        }

        // Add or replace the requested result for validation.
        winnersByGame.put(
                request.gameNumber(),
                request.winnerTeamId()
        );

        int gameCount = winnersByGame.size();
        int lastGameNumber = winnersByGame.isEmpty()
                ? 0
                : ((TreeMap<Integer, Long>) winnersByGame)
                        .lastKey();

        // Games must be consecutive, starting at 1.
        if (gameCount != lastGameNumber
                || gameCount > maxGames
                || winnersByGame.values().stream().anyMatch(Objects::isNull)) {
            throw new BusinessValidationException(
                    "Record completed games consecutively, starting at 1."
            );
        }

        long winsA = 0;
        long winsB = 0;

        for (Long winnerId : winnersByGame.values()) {

            if (winnerId.equals(match.getTeamAId())) {
                winsA++;
            } else if (winnerId.equals(match.getTeamBId())) {
                winsB++;
            } else {
                throw new BusinessValidationException(
                        "An existing game has an invalid winner."
                );
            }
        }

        // Calculate the series winner.
        if (winsA > requiredWins
                || winsB > requiredWins
                || (winsA == requiredWins && winsB == requiredWins)) {
            throw new BusinessValidationException(
                    "These results exceed the series win limit."
            );
        }

        Long matchWinner = null;

        if (winsA == requiredWins) {
            matchWinner = match.getTeamAId();
        } else if (winsB == requiredWins) {
            matchWinner = match.getTeamBId();
        }

        // The deciding win must be the final recorded game.
        if (matchWinner != null
                && !Objects.equals(
                        winnersByGame.get(lastGameNumber),
                        matchWinner
                )) {
            throw new BusinessValidationException(
                    "A game was recorded after the series was decided."
            );
        }

        // Find an existing game with the same game number.
        MatchDocument.Game game = games.stream()
                .filter(g -> Objects.equals(
                        g.getGameNumber(),
                        request.gameNumber()
                ))
                .findFirst()
                .orElse(null);

        LocalDateTime now = LocalDateTime.now().withNano(0);

        if (game == null) {
            // Generate a unique ID for a new embedded game.
            long gameId = sequenceService.nextId(
                    "games",
                    getMaximumGameId()
            );

            game = new MatchDocument.Game();
            game.setGameId(gameId);
            game.setGameNumber(request.gameNumber());
            game.setCreatedAt(now);
            game.setPlayerStats(new ArrayList<>());
            games.add(game);
        }

        // Update the result while preserving existing player statistics,
        // patch information and item selections.
        game.setWinnerTeamId(request.winnerTeamId());
        game.setStartedAt(request.startedAt());
        game.setEndedAt(request.endedAt());

        games.sort(
                Comparator.comparing(MatchDocument.Game::getGameNumber)
        );

        match.setGames(games);

        // Update the match result and status.
        String oldStatus = match.getStatus();

        String newStatus = matchWinner == null
                ? MatchStatus.IN_PROGRESS.name()
                : MatchStatus.COMPLETED.name();

        match.setWinnerTeamId(matchWinner);
        match.setStatus(newStatus);

        // Reproduce the MySQL status-history trigger.
        if (!Objects.equals(oldStatus, newStatus)) {

            MatchDocument.MatchStatusHistory history =
                    new MatchDocument.MatchStatusHistory();

            history.setHistoryId(
                    sequenceService.nextId(
                            "match_status_history",
                            getMaximumHistoryId()
                    )
            );

            history.setOldStatus(oldStatus);
            history.setNewStatus(newStatus);
            history.setChangedAt(now);

            List<MatchDocument.MatchStatusHistory> historyList =
                    match.getStatusHistory() == null
                            ? new ArrayList<>()
                            : new ArrayList<>(match.getStatusHistory());

            historyList.add(history);
            match.setStatusHistory(historyList);
        }

        // Save the updated match document.
        matchRepository.save(match);
    }

    // Find a match or throw a not-found exception.
    private MatchDocument findById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Match with id " + id + " not found."
                ));
    }

    // Convert a match document into the API response DTO.
    private MatchDetailsResponse toResponse(MatchDocument match) {

        TeamDocument teamA = teamRepository.findById(match.getTeamAId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team A with id " + match.getTeamAId() + " not found."
                ));

        TeamDocument teamB = teamRepository.findById(match.getTeamBId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team B with id " + match.getTeamBId() + " not found."
                ));

        return new MatchDetailsResponse(
                match.getId(),
                match.getTournamentId(),
                teamA.getId(),
                teamA.getName(),
                teamB.getId(),
                teamB.getName(),
                MatchFormat.valueOf(match.getFormat()),
                MatchStatus.valueOf(match.getStatus()),
                match.getWinnerTeamId(),
                match.getScheduledAt(),
                match.getCreatedAt()
        );
    }

    // Find the highest game ID across all embedded match games.
    private long getMaximumGameId() {
        return matchRepository.findAll().stream()
                .filter(match -> match.getGames() != null)
                .flatMap(match -> match.getGames().stream())
                .map(MatchDocument.Game::getGameId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
    }

    // Find the highest embedded match-status-history ID.
    private long getMaximumHistoryId() {
        return matchRepository.findAll().stream()
                .filter(match -> match.getStatusHistory() != null)
                .flatMap(match -> match.getStatusHistory().stream())
                .map(MatchDocument.MatchStatusHistory::getHistoryId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
    }
}
