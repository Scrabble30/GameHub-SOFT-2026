
package com.gamehub.service.graph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.graph.GraphCoachRepository;

@Service
public class GraphCoachService {

    private final GraphCoachRepository coaches;

    public GraphCoachService(GraphCoachRepository coaches) {
        this.coaches = coaches;
    }

    public CoachResponse getById(long id) {
        return coaches.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coach with id " + id + " not found."
                ));
    }

    public Page<CoachResponse> getAll(Pageable pageable) {
        return coaches.findAll(pageable);
    }

    public CoachResponse create(CoachRequest request) {
        return coaches.create(request);
    }

    public CoachResponse update(long id, CoachRequest request) {
        return coaches.update(id, request);
    }

    public void delete(long id) {
        coaches.delete(id);
    }
}
