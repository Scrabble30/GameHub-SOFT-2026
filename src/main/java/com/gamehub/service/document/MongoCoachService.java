
package com.gamehub.service.document;

import java.util.ArrayList;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.entity.document.CoachDocument;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.CoachDocumentRepository;

@Service
public class MongoCoachService {

    private final CoachDocumentRepository coachRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoCoachService(
            CoachDocumentRepository coachRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate
    ) {
        this.coachRepository = coachRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
    }

    // Create a coach.
    public CoachResponse createCoach(CoachRequest request) {

        CoachDocument latestCoach = mongoTemplate.findOne(
                new Query()
                        .with(Sort.by(Sort.Direction.DESC, "id"))
                        .limit(1),
                CoachDocument.class
        );

        long currentMaximumId = latestCoach == null
                ? 0L
                : latestCoach.getId();

        long id = sequenceService.nextId(
                "coaches",
                currentMaximumId
        );

        CoachDocument coach = new CoachDocument();

        coach.setId(id);
        coach.setName(request.name());
        coach.setNickname(request.nickname());
        coach.setNationality(request.nationality());
        coach.setTeamHistory(new ArrayList<>());

        return toResponse(coachRepository.save(coach));
    }

    // Retrieve a coach by ID.
    public CoachResponse getCoachById(Long id) {
        return toResponse(findById(id));
    }

    // Retrieve coaches with pagination.
    public Page<CoachResponse> getAllCoaches(Pageable pageable) {
        return coachRepository.findAll(pageable)
                .map(this::toResponse);
    }

    // Update an existing coach.
    public CoachResponse updateCoach(Long id, CoachRequest request) {

        CoachDocument coach = findById(id);

        coach.setName(request.name());
        coach.setNickname(request.nickname());
        coach.setNationality(request.nationality());

        // Preserve the existing embedded team history.
        return toResponse(coachRepository.save(coach));
    }

    // Delete a coach if no team history exists.
    public void deleteCoach(Long id) {

        CoachDocument coach = findById(id);

        if (coach.getTeamHistory() != null
                && !coach.getTeamHistory().isEmpty()) {

            throw new ResourceConflictException(
                    "The coach cannot be deleted because they have team history."
            );
        }

        coachRepository.delete(coach);
    }

    // Find a coach or throw a not-found exception.
    private CoachDocument findById(Long id) {
        return coachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coach with id " + id + " not found."
                ));
    }

    // Convert a MongoDB document into the API response DTO.
    private CoachResponse toResponse(CoachDocument coach) {
        return new CoachResponse(
                coach.getId(),
                coach.getName(),
                coach.getNickname(),
                coach.getNationality()
        );
    }
}
