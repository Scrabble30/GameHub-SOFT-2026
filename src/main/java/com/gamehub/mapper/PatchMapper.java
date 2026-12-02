package com.gamehub.mapper;

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.entity.jpa.Patch;

import org.springframework.stereotype.Component;

@Component
public class PatchMapper {

    // Turn the incoming data into a new entity.
    public Patch toEntity(PatchRequest request) {
        return new Patch(
                request.version().trim(),
                request.releaseDate());
    }

    // Return only the fields included in the API response.
    public PatchResponse toResponse(Patch patch) {
        return new PatchResponse(
                patch.getId(),
                patch.getVersion(),
                patch.getReleaseDate());
    }
}
