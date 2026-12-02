
package com.gamehub.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.VenueResponse;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.entity.document.TournamentDocument;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.TournamentDocumentRepository;

@Service
public class MongoTournamentService {

    private final TournamentDocumentRepository tournamentRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoTournamentService(
            TournamentDocumentRepository tournamentRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate
    ) {
        this.tournamentRepository = tournamentRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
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
}
