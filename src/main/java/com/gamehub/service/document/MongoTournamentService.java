
package com.gamehub.service.document;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.MatchResponse;
import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.dto.VenueResponse;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.entity.document.TeamDocument;
import com.gamehub.entity.document.TournamentDocument;
import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.MatchDocumentRepository;
import com.gamehub.repository.document.TeamDocumentRepository;
import com.gamehub.repository.document.TournamentDocumentRepository;

@Service
public class MongoTournamentService {

    private final TournamentDocumentRepository tournamentRepository;
    private final TeamDocumentRepository teamRepository;
    private final MatchDocumentRepository matchRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoTournamentService(
            TournamentDocumentRepository tournamentRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate,
            TeamDocumentRepository teamRepository,
            MatchDocumentRepository matchRepository
    ) {
        this.tournamentRepository = tournamentRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
    }

    // Create a new tournament.
    public TournamentResponse createTournament(TournamentRequest request) {
        validateTournamentDates(request);

        TournamentDocument latestTournament = mongoTemplate.findOne(
                new Query()
                        .with(Sort.by(Sort.Direction.DESC, "id"))
                        .limit(1),
                TournamentDocument.class
        );

        long currentMaximumId = latestTournament == null
                ? 0L
                : latestTournament.getId();

        long id = sequenceService.nextId(
                "tournaments",
                currentMaximumId
        );

        TournamentDocument tournament = new TournamentDocument(
                id,
                request.name().trim(),
                request.startDate(),
                request.endDate(),
                LocalDateTime.now().withNano(0),
                new ArrayList<>()
        );

        return toResponse(tournamentRepository.save(tournament));
    }

    // Retrieve one tournament by ID.
    public TournamentResponse getTournamentById(Long id) {
        return toResponse(findById(id));
    }

    // Return tournaments using filtering, sorting and pagination.
    public Page<TournamentResponse> getAllTournaments(
            TournamentFilter filter,
            Pageable pageable
    ) {
        Query query = buildTournamentQuery(filter);

        // Count before applying pagination.
        long total = mongoTemplate.count(
                query,
                TournamentDocument.class
        );

        query.with(pageable);

        List<TournamentResponse> tournaments = mongoTemplate.find(
                query,
                TournamentDocument.class
        ).stream()
                .map(this::toResponse)
                .toList();

        return new PageImpl<>(tournaments, pageable, total);
    }

    // Update an existing tournament.
    public TournamentResponse updateTournament(
            Long id,
            TournamentRequest request
    ) {
        validateTournamentDates(request);

        TournamentDocument tournament = findById(id);

        tournament.setName(request.name().trim());
        tournament.setStartDate(request.startDate());
        tournament.setEndDate(request.endDate());

        // The existing venue and registered teams are preserved.
        return toResponse(tournamentRepository.save(tournament));
    }

    // Delete a tournament if it has no registrations or matches.
    public void deleteTournament(Long id) {
        TournamentDocument tournament = findById(id);

        boolean hasRegisteredTeams =
                tournament.getRegisteredTeams() != null
                && !tournament.getRegisteredTeams().isEmpty();

        boolean hasMatches = mongoTemplate.exists(
                Query.query(Criteria.where("tournamentId").is(id)),
                MatchDocument.class
        );

        if (hasRegisteredTeams || hasMatches) {
            throw new ResourceConflictException(
                    "The tournament cannot be deleted because it has registered teams or matches."
            );
        }

        tournamentRepository.delete(tournament);
    }

    // Build the MongoDB query from the optional filters.
    private Query buildTournamentQuery(TournamentFilter filter) {
    Query query = new Query();

    if (filter == null) {
        return query;
    }

    List<Criteria> criteria = new ArrayList<>();

    // Filter by tournament name.
    if (filter.name() != null && !filter.name().isBlank()) {
        criteria.add(
                Criteria.where("name").regex(
                        Pattern.compile(
                                Pattern.quote(filter.name().trim()),
                                Pattern.CASE_INSENSITIVE
                        )
                )
        );
    }

    // Find tournaments starting on or after the given date.
    if (filter.startDateGte() != null) {
        criteria.add(
                Criteria.where("startDate").gte(filter.startDateGte())
        );
    }

    if (!criteria.isEmpty()) {
        query.addCriteria(
                new Criteria().andOperator(
                        criteria.toArray(new Criteria[0])
                )
        );
    }

    return query;
}

    // Check that the tournament dates are valid.
    private void validateTournamentDates(TournamentRequest request) {
        if (request.startDate() != null
                && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {

            throw new BusinessValidationException(
                    "End date cannot be before start date"
            );
        }
    }

    // Find a tournament or throw a not-found exception.
    private TournamentDocument findById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tournament with id " + id + " not found."
                ));
    }

    // Convert a MongoDB document into the API response DTO.
    private TournamentResponse toResponse(TournamentDocument tournament) {
        TournamentDocument.VenueSummary venue = tournament.getVenue();

        return new TournamentResponse(
                tournament.getId(),
                tournament.getName(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getCreatedAt(),
                venue == null
                        ? null
                        : new VenueResponse(
                                venue.getVenueId(),
                                venue.getName(),
                                venue.getCity(),
                                venue.getCountry(),
                                venue.getCapacity())
        );
    }



public TournamentTeamResponse registerTeam(Long tournamentId, Long teamId) {

    // Find the tournament.
    TournamentDocument tournament = findById(tournamentId);

    // Find the team.
    TeamDocument team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Team with id " + teamId + " not found."
            ));

    // Initialize the embedded list if it doesn't exist.
    if (tournament.getRegisteredTeams() == null) {
        tournament.setRegisteredTeams(new ArrayList<>());
    }

    // Prevent registering the same team twice.
    boolean alreadyRegistered = tournament.getRegisteredTeams()
            .stream()
            .anyMatch(registration ->
                    registration.getTeamId().equals(teamId)
            );

    if (alreadyRegistered) {
        throw new ResourceConflictException("Team is already registered");
    }

    // Create the embedded registration.
    LocalDateTime registeredAt = LocalDateTime.now().withNano(0);

    TournamentDocument.RegisteredTeam registration =
            new TournamentDocument.RegisteredTeam(teamId, registeredAt);

    tournament.getRegisteredTeams().add(registration);

    // Save the updated tournament document.
    tournamentRepository.save(tournament);

    // Return the same response DTO as the MySQL implementation.
    return new TournamentTeamResponse(
            tournament.getId(),
            tournament.getName(),
            team.getId(),
            team.getName(),
            registeredAt
    );
}



public MatchResponse scheduleMatch(Long tournamentId, MatchRequest request) {

    // Find the tournament.
    TournamentDocument tournament = findById(tournamentId);

    // Validate the request.
    if (request.teamAId() == null || request.teamBId() == null) {
        throw new BusinessValidationException(
                "Both teams must be selected."
        );
    }

    if (Objects.equals(request.teamAId(), request.teamBId())) {
        throw new BusinessValidationException(
                "A team cannot play against itself."
        );
    }

    if (request.format() == null) {
        throw new BusinessValidationException(
                "Match format must be specified."
        );
    }

    // Find both teams.
    TeamDocument teamA = teamRepository.findById(request.teamAId())
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Team A with id " + request.teamAId() + " not found."
            ));

    TeamDocument teamB = teamRepository.findById(request.teamBId())
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Team B with id " + request.teamBId() + " not found."
            ));

    // Check that both teams are registered in this tournament.
    List<TournamentDocument.RegisteredTeam> registrations =
            tournament.getRegisteredTeams() == null
                    ? List.of()
                    : tournament.getRegisteredTeams();

    boolean teamARegistered = registrations.stream()
            .anyMatch(registration ->
                    Objects.equals(registration.getTeamId(), teamA.getId())
            );

    boolean teamBRegistered = registrations.stream()
            .anyMatch(registration ->
                    Objects.equals(registration.getTeamId(), teamB.getId())
            );

    if (!teamARegistered) {
        throw new BusinessValidationException(
                "Team A is not registered in this tournament."
        );
    }

    if (!teamBRegistered) {
        throw new BusinessValidationException(
                "Team B is not registered in this tournament."
        );
    }

    // Find the highest existing match ID.
    MatchDocument latestMatch = mongoTemplate.findOne(
            new Query()
                    .with(Sort.by(Sort.Direction.DESC, "id"))
                    .limit(1),
            MatchDocument.class
    );

    long currentMaximumId = latestMatch == null
            ? 0L
            : latestMatch.getId();

    // Generate a new match ID.
    long id = sequenceService.nextId("matches", currentMaximumId);

    // Create the match document.
    MatchDocument match = new MatchDocument();

    match.setId(id);
    match.setTournamentId(tournamentId);
    match.setTeamAId(teamA.getId());
    match.setTeamBId(teamB.getId());
    match.setFormat(request.format().name());
    match.setStatus(MatchStatus.SCHEDULED.name());
    match.setScheduledAt(request.scheduledAt());
    match.setCreatedAt(LocalDateTime.now().withNano(0));

    // New matches have no results or games yet.
    match.setWinnerTeamId(null);
    match.setStatusHistory(new ArrayList<>());
    match.setGames(new ArrayList<>());

    MatchDocument savedMatch = matchRepository.save(match);

    // Return the same response structure as the MySQL endpoint.
    return new MatchResponse(
            savedMatch.getId(),
            tournament.getId(),
            teamA.getId(),
            teamA.getName(),
            teamB.getId(),
            teamB.getName(),
            MatchFormat.valueOf(savedMatch.getFormat()),
            MatchStatus.valueOf(savedMatch.getStatus()),
            savedMatch.getScheduledAt()
    );
}

//replacment for the MySQL stored procedure, as we cant store stored procedures in MongoDB
public List<TournamentStandingResponse> getTournamentStandings(
        Long tournamentId
) {
    // Verify that the tournament exists.
    TournamentDocument tournament = findById(tournamentId);

    // Get all registered team IDs.
    if (tournament.getRegisteredTeams() == null
            || tournament.getRegisteredTeams().isEmpty()) {
        return List.of();
    }

    List<Long> teamIds = tournament.getRegisteredTeams().stream()
            .map(TournamentDocument.RegisteredTeam::getTeamId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

    // Retrieve the corresponding team documents.
    Map<Long, TeamDocument> teams = new HashMap<>();

    for (TeamDocument team : teamRepository.findAllById(teamIds)) {
        teams.put(team.getId(), team);
    }

    // Initialize statistics for every registered team.
    Map<Long, Long> matchesPlayed = new HashMap<>();
    Map<Long, Long> wins = new HashMap<>();

    for (Long teamId : teamIds) {
        matchesPlayed.put(teamId, 0L);
        wins.put(teamId, 0L);
    }

    // Only completed matches count towards standings.
    Query query = Query.query(
            Criteria.where("tournamentId").is(tournamentId)
                    .and("status").is(MatchStatus.COMPLETED.name())
    );

    List<MatchDocument> completedMatches = mongoTemplate.find(
            query,
            MatchDocument.class
    );

    // Calculate matches played and wins.
    for (MatchDocument match : completedMatches) {

        Long teamAId = match.getTeamAId();
        Long teamBId = match.getTeamBId();
        Long winnerId = match.getWinnerTeamId();

        if (matchesPlayed.containsKey(teamAId)) {
            matchesPlayed.merge(teamAId, 1L, Long::sum);

            if (Objects.equals(winnerId, teamAId)) {
                wins.merge(teamAId, 1L, Long::sum);
            }
        }

        if (matchesPlayed.containsKey(teamBId)
                && !Objects.equals(teamAId, teamBId)) {

            matchesPlayed.merge(teamBId, 1L, Long::sum);

            if (Objects.equals(winnerId, teamBId)) {
                wins.merge(teamBId, 1L, Long::sum);
            }
        }
    }

    // Build the response for each registered team.
    List<TournamentStandingResponse> standings = new ArrayList<>();

    for (Long teamId : teamIds) {
        TeamDocument team = teams.get(teamId);

        // Match the MySQL procedure's inner join with teams.
        if (team == null) {
            continue;
        }

        long played = matchesPlayed.get(teamId);
        long teamWins = wins.get(teamId);
        long losses = played - teamWins;

        // Match the MySQL procedure's percentage calculation.
        BigDecimal winRate = null;

        if (played > 0) {
            winRate = BigDecimal.valueOf(teamWins)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            BigDecimal.valueOf(played),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        standings.add(new TournamentStandingResponse(
                teamId,
                team.getName(),
                played,
                teamWins,
                losses,
                winRate
        ));
    }

    // Sort by wins, win rate, team name and team ID.
    standings.sort(
            Comparator.comparing(
                    TournamentStandingResponse::wins,
                    Comparator.reverseOrder()
            ).thenComparing(
                    TournamentStandingResponse::matchWinRate,
                    Comparator.nullsLast(Comparator.reverseOrder())
            ).thenComparing(
                    TournamentStandingResponse::teamName
            ).thenComparing(
                    TournamentStandingResponse::teamId
            )
    );

    return standings;
}

}
