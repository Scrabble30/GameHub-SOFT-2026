
package com.gamehub.service.document;

import java.time.LocalDateTime;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.entity.document.CoachDocument;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.entity.document.PlayerDocument;
import com.gamehub.entity.document.TeamDocument;
import com.gamehub.entity.document.TournamentDocument;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.TeamDocumentRepository;

@Service
public class MongoTeamService {

    private final TeamDocumentRepository teamRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoTeamService(
            TeamDocumentRepository teamRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate
    ) {
        this.teamRepository = teamRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
    }

    // Create a new team.
    public TeamDto create(TeamRequestDto dto) {
        String name = dto.name().trim();

        if (teamRepository.existsByNameIgnoreCase(name)) {
            throw new ResourceConflictException(
                    "A team with this name already exists."
            );
        }

        // Find the highest existing team ID.
        TeamDocument latestTeam = mongoTemplate.findOne(
                new Query()
                        .with(Sort.by(Sort.Direction.DESC, "id"))
                        .limit(1),
                TeamDocument.class
        );

        long currentMaximumId = latestTeam == null
                ? 0L
                : latestTeam.getId();

        // Generate a new ID using the shared MongoDB sequence service.
        long id = sequenceService.nextId("teams", currentMaximumId);

        TeamDocument team = new TeamDocument(
                id,
                name,
                dto.shortName(),
                LocalDateTime.now().withNano(0)
        );

        try {
            return toDto(teamRepository.save(team));
        } catch (DuplicateKeyException ex) {
            throw new ResourceConflictException(
                    "The team could not be saved; the name may already exist."
            );
        }
    }

    // Find one team by ID.
    public TeamDto getById(Long id) {
        return toDto(findById(id));
    }

    // Return a filtered and paginated list of teams.
    public Page<TeamDto> getAll(TeamFilter filter, Pageable pageable) {

        String name = filter == null ? null : filter.name();
        String shortName = filter == null ? null : filter.shortName();

        boolean hasName = name != null && !name.isBlank();
        boolean hasShortName = shortName != null && !shortName.isBlank();

        Page<TeamDocument> teams;

        if (hasName && hasShortName) {
            teams = teamRepository
                    .findByNameContainingIgnoreCaseAndShortNameContainingIgnoreCase(
                            name, shortName, pageable
                    );
        } else if (hasName) {
            teams = teamRepository.findByNameContainingIgnoreCase(
                    name, pageable
            );
        } else if (hasShortName) {
            teams = teamRepository.findByShortNameContainingIgnoreCase(
                    shortName, pageable
            );
        } else {
            teams = teamRepository.findAll(pageable);
        }

        return teams.map(this::toDto);
    }

    // Update an existing team's editable fields.
    public TeamDto update(Long id, TeamRequestDto dto) {
        TeamDocument team = findById(id);
        String name = dto.name().trim();

        if (teamRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ResourceConflictException(
                    "A team with this name already exists."
            );
        }

        team.setName(name);
        team.setShortName(dto.shortName());

        try {
            return toDto(teamRepository.save(team));
        } catch (DuplicateKeyException ex) {
            throw new ResourceConflictException(
                    "The team could not be saved; the name may already exist."
            );
        }
    }

    // Delete a team only when no other documents reference it.
    public void deleteById(Long id) {
        TeamDocument team = findById(id);

        if (isTeamReferenced(id)) {
            throw new ResourceConflictException(
                    "The team cannot be deleted because it is referenced by other records."
            );
        }

        teamRepository.delete(team);
    }

    // Check references across the MongoDB document collections.
    private boolean isTeamReferenced(Long teamId) {

        return existsReference(
                PlayerDocument.class, "teamHistory.teamId", teamId
        ) || existsReference(
                CoachDocument.class, "teamHistory.teamId", teamId
        ) || existsReference(
                TournamentDocument.class, "registeredTeams.teamId", teamId
        ) || existsReference(
                MatchDocument.class, "teamAId", teamId
        ) || existsReference(
                MatchDocument.class, "teamBId", teamId
        ) || existsReference(
                MatchDocument.class, "winnerTeamId", teamId
        ) || existsReference(
                MatchDocument.class, "games.winnerTeamId", teamId
        ) || existsReference(
                MatchDocument.class, "games.playerStats.teamId", teamId
        );
    }

    private boolean existsReference(
            Class<?> documentClass,
            String field,
            Long teamId
    ) {
        Query query = Query.query(
                Criteria.where(field).is(teamId)
        );

        return mongoTemplate.exists(query, documentClass);
    }

    // Find a team or throw a 404-style exception.
    private TeamDocument findById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team with id " + id + " not found."
                ));
    }

    // Convert a MongoDB document into the API response DTO.
    private TeamDto toDto(TeamDocument team) {
        return new TeamDto(
                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getCreatedAt()
        );
    }
}
