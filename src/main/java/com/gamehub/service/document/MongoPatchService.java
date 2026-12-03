
package com.gamehub.service.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.entity.document.PatchDocument;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.document.PatchDocumentRepository;

@Service
public class MongoPatchService {

    private final PatchDocumentRepository patchRepository;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    public MongoPatchService(
            PatchDocumentRepository patchRepository,
            MongoIdSequenceService sequenceService,
            MongoTemplate mongoTemplate
    ) {
        this.patchRepository = patchRepository;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
    }

    // Create a new patch.
    public PatchResponse createPatch(PatchRequest request) {
        String version = request.version().trim();

        checkDuplicateVersion(version, null);

        PatchDocument latestPatch = mongoTemplate.findOne(
                new Query()
                        .with(Sort.by(Sort.Direction.DESC, "id"))
                        .limit(1),
                PatchDocument.class
        );

        long currentMaximumId = latestPatch == null
                ? 0L
                : latestPatch.getId();

        long id = sequenceService.nextId("patches", currentMaximumId);

        PatchDocument patch = new PatchDocument(
                id,
                version,
                request.releaseDate()
        );

        return toResponse(patchRepository.save(patch));
    }

    // Retrieve one patch by ID.
    public PatchResponse getPatchById(Long id) {
        return toResponse(findById(id));
    }

    // Retrieve patches using pagination.
    public Page<PatchResponse> getAllPatches(Pageable pageable) {
        return patchRepository.findAll(pageable)
                .map(this::toResponse);
    }

    // Update an existing patch.
    public PatchResponse updatePatch(Long id, PatchRequest request) {
        PatchDocument patch = findById(id);
        String version = request.version().trim();

        // Only check for duplicates when the version is changing.
        checkDuplicateVersion(version, patch.getVersion());

        patch.setVersion(version);
        patch.setReleaseDate(request.releaseDate());

        return toResponse(patchRepository.save(patch));
    }

    // Delete a patch only when no game references it.
    public void deletePatch(Long id) {
        PatchDocument patch = findById(id);

        boolean isUsedByGame = mongoTemplate.exists(
                Query.query(
                        new Criteria().orOperator(
                                Criteria.where("games.patchId").is(id),
                                Criteria.where("games.patch.patchId").is(id)
                        )
                ),
                MatchDocument.class
        );

        if (isUsedByGame) {
            throw new ResourceConflictException(
                    "The patch cannot be deleted because it is used by one or more games."
            );
        }

        patchRepository.delete(patch);
    }

    // Check whether another patch already uses this version.
    private void checkDuplicateVersion(String version, String currentVersion) {
        if (version.equals(currentVersion)) {
            return;
        }

        boolean alreadyExists = mongoTemplate.exists(
                Query.query(Criteria.where("version").is(version)),
                PatchDocument.class
        );

        if (alreadyExists) {
            throw new ResourceConflictException(
                    "A patch with version " + version + " already exists."
            );
        }
    }

    // Find a patch or throw a not-found exception.
    private PatchDocument findById(Long id) {
        return patchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patch with id " + id + " not found."
                ));
    }

    // Convert a MongoDB document into the API response DTO.
    private PatchResponse toResponse(PatchDocument patch) {
        return new PatchResponse(
                patch.getId(),
                patch.getVersion(),
                patch.getReleaseDate()
        );
    }
}
