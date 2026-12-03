
package com.gamehub.service.graph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.repository.graph.GraphVenueRepository;

@Service
public class GraphVenueService {

    private final GraphVenueRepository venues;

    public GraphVenueService(GraphVenueRepository venues) {
        this.venues = venues;
    }

    public VenueResponse getById(long id) {
        return venues.findById(id)
                .orElseThrow(() -> new com.gamehub.exception.ResourceNotFoundException(
                        "Venue with id " + id + " not found."
                ));
    }

    public Page<VenueResponse> getAll(Pageable pageable) {
        return venues.findAll(pageable);
    }

    public VenueResponse create(VenueRequest request) {
        return venues.create(request);
    }

    public VenueResponse update(long id, VenueRequest request) {
        return venues.update(id, request);
    }

    public void delete(long id) {
        venues.delete(id);
    }
}
