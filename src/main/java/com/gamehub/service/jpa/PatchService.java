package com.gamehub.service.jpa;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.entity.jpa.Patch;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.PatchMapper;
import com.gamehub.repository.jpa.PatchRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatchService {

    private final PatchRepository patchRepository;
    private final PatchMapper patchMapper;

    @Transactional
    public PatchResponse createPatch(PatchRequest request) {
        String version = request.version().trim();

        if (patchRepository.existsByVersion(version)) {
            throw new ResourceConflictException(
                    "A patch with version " + version + " already exists.");
        }

        Patch patch = patchMapper.toEntity(request);

        return patchMapper.toResponse(patchRepository.save(patch));
    }

    public PatchResponse getPatchById(Long id) {
        return patchMapper.toResponse(getPatchOrThrow(id));
    }

    public Page<PatchResponse> getAllPatches(Pageable pageable) {
        return patchRepository.findAll(pageable)
                .map(patchMapper::toResponse);
    }

    @Transactional
    public PatchResponse updatePatch(Long id, PatchRequest request) {
        Patch patch = getPatchOrThrow(id);
        String version = request.version().trim();

        // Only check for duplicates when the version is actually changing.
        if (!patch.getVersion().equals(version) && patchRepository.existsByVersion(version)) {
            throw new ResourceConflictException(
                    "A patch with version " + version + " already exists.");
        }

        patch.setVersion(version);
        patch.setReleaseDate(request.releaseDate());

        return patchMapper.toResponse(patchRepository.save(patch));
    }

    @Transactional
    public void deletePatch(Long id) {
        Patch patch = getPatchOrThrow(id);
        try {
            patchRepository.delete(patch);
            // Force the DELETE now so a foreign-key violation is caught here.
            patchRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResourceConflictException(
                    "The patch cannot be deleted because it is used by one or more games.");
        }
    }

    private Patch getPatchOrThrow(Long id) {
        return patchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patch with id " + id + " not found."));
    }
}
