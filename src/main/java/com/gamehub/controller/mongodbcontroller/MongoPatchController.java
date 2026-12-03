
package com.gamehub.controller.mongodbcontroller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.service.MongoPatchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mongodb/patches")
@Tag(name = "MongoDB", description = "GameHub resources stored in the MongoDB database")
public class MongoPatchController {

    private final MongoPatchService patchService;

    @Operation(summary = "Create a patch")
    @PostMapping
    public ResponseEntity<PatchResponse> createPatch(
            @Valid @RequestBody PatchRequest request) {

        PatchResponse response = patchService.createPatch(request);

        return ResponseEntity
                .created(URI.create("/api/mongodb/patches/" + response.id()))
                .body(response);
    }

    @Operation(summary = "Get a patch by ID")
    @GetMapping("/{id}")
    public PatchResponse getPatchById(@PathVariable Long id) {
        return patchService.getPatchById(id);
    }

    @Operation(summary = "List patches")
    @GetMapping
    public Page<PatchResponse> getAllPatches(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return patchService.getAllPatches(pageable);
    }

    @Operation(summary = "Update a patch")
    @PutMapping("/{id}")
    public PatchResponse updatePatch(
            @PathVariable Long id,
            @Valid @RequestBody PatchRequest request) {
        return patchService.updatePatch(id, request);
    }

    @Operation(summary = "Delete a patch")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatch(@PathVariable Long id) {
        patchService.deletePatch(id);
        return ResponseEntity.noContent().build();
    }
}
