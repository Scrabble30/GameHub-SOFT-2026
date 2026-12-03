package com.gamehub.controller.jpa;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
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

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.service.jpa.VenueService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/venues")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class VenueController {

    private final VenueService venueService;

    @Operation(summary = "Create a venue")
    @PostMapping
    public ResponseEntity<VenueResponse> createVenue(
            @Valid @RequestBody VenueRequest request) {

        VenueResponse response = venueService.createVenue(request);

        return ResponseEntity
                .created(URI.create("/api/mysql/venues/" + response.id()))
                .body(response);
    }

    @Operation(summary = "Get a venue by ID")
    @GetMapping("/{id}")
    public VenueResponse getVenueById(@PathVariable Long id) {
        return venueService.getVenueById(id);
    }

    @Operation(summary = "List venues")
    @GetMapping
    public Page<VenueResponse> getAllVenues(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return venueService.getAllVenues(pageable);
    }

    @Operation(summary = "Update a venue")
    @PutMapping("/{id}")
    public VenueResponse updateVenue(
            @PathVariable Long id, @Valid @RequestBody VenueRequest request) {
        return venueService.updateVenue(id, request);
    }

    @Operation(summary = "Delete a venue")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVenue(@PathVariable Long id) {
        venueService.deleteVenue(id);
        return ResponseEntity.noContent().build();
    }
}
