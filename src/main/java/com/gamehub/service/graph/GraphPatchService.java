
package com.gamehub.service.graph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.graph.GraphPatchRepository;

@Service
public class GraphPatchService {

    private final GraphPatchRepository patches;

    public GraphPatchService(GraphPatchRepository patches) {
        this.patches = patches;
    }

    public PatchResponse getById(long id) {
        return patches.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patch with id " + id + " not found."
                ));
    }

    public Page<PatchResponse> getAll(Pageable pageable) {
        return patches.findAll(pageable);
    }

    public PatchResponse create(PatchRequest request) {
        return patches.create(request);
    }

    public PatchResponse update(long id, PatchRequest request) {
        return patches.update(id, request);
    }

    public void delete(long id) {
        patches.delete(id);
    }
}
