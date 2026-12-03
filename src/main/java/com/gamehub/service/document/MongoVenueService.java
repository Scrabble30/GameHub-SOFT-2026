
package com.gamehub.service.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.entity.document.TournamentDocument;
import com.gamehub.entity.document.VenueDocument;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.VenueDocumentRepository;

@Service
public class MongoVenueService {

    private final VenueDocumentRepository venueRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoVenueService(
            VenueDocumentRepository venueRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate
    ) {
        this.venueRepository = venueRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
    }

    // Create a new venue.
    public VenueResponse createVenue(VenueRequest request) {

        VenueDocument latestVenue = mongoTemplate.findOne(
                new Query()
                        .with(Sort.by(Sort.Direction.DESC, "id"))
                        .limit(1),
                VenueDocument.class
        );

        long currentMaximumId = latestVenue == null
                ? 0L
                : latestVenue.getId();

        long id = sequenceService.nextId("venues", currentMaximumId);

        VenueDocument venue = new VenueDocument(
                id,
                request.name().trim(),
                request.city().trim(),
                request.country().trim(),
                request.capacity()
        );

        return toResponse(venueRepository.save(venue));
    }

    // Retrieve one venue by ID.
    public VenueResponse getVenueById(Long id) {
        return toResponse(findById(id));
    }

    // Retrieve venues using pagination.
    public Page<VenueResponse> getAllVenues(Pageable pageable) {
        return venueRepository.findAll(pageable)
                .map(this::toResponse);
    }

    // Update an existing venue.
    public VenueResponse updateVenue(Long id, VenueRequest request) {

        VenueDocument venue = findById(id);

        venue.setName(request.name().trim());
        venue.setCity(request.city().trim());
        venue.setCountry(request.country().trim());
        venue.setCapacity(request.capacity());

        return toResponse(venueRepository.save(venue));
    }

    // Delete a venue only when no tournament references it.
    public void deleteVenue(Long id) {

        VenueDocument venue = findById(id);

        boolean isUsedByTournament = mongoTemplate.exists(
                Query.query(
                        new Criteria().orOperator(
                                Criteria.where("venueId").is(id),
                                Criteria.where("venue.venueId").is(id)
                        )
                ),
                TournamentDocument.class
        );

        if (isUsedByTournament) {
            throw new ResourceConflictException(
                    "The venue cannot be deleted because it is used by one or more tournaments."
            );
        }

        venueRepository.delete(venue);
    }

    // Find a venue or throw a not-found exception.
    private VenueDocument findById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Venue with id " + id + " not found."
                ));
    }

    // Convert a MongoDB document into the API response DTO.
    private VenueResponse toResponse(VenueDocument venue) {
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getCity(),
                venue.getCountry(),
                venue.getCapacity()
        );
    }
}
