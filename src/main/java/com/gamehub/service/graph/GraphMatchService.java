package com.gamehub.service.graph;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.dto.GameResultRequest;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.graph.GraphMatchRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GraphMatchService {
    private final GraphMatchRepository matches;
    public GraphMatchService(GraphMatchRepository matches) {
        this.matches = matches;
    }
    public void recordGameResult(long id, GameResultRequest request) {
        matches.recordGameResult(id, request);
    }
    public List<MatchDetailsResponse> getAll() {
        return matches.findAll();
    }
    public MatchDetailsResponse getById(long id) {
        return matches.findById(id).orElseThrow(() -> new ResourceNotFoundException("Match with id " + id + " not found."));
    }
}
