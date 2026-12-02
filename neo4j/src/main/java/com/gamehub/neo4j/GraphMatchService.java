package com.gamehub.neo4j;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GraphMatchService {
    private final GraphMatchRepository matches;
    public GraphMatchService(GraphMatchRepository matches) { this.matches = matches; }
    public List<MatchDetailsResponse> getAll() { return matches.findAll(); }
    public MatchDetailsResponse getById(long id) {
        return matches.findById(id).orElseThrow(() -> new ResourceNotFoundException("Match with id " + id + " not found."));
    }
}
