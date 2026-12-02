package com.gamehub.neo4j.service;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.dto.GameResultRequest;
import com.gamehub.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GraphMatchService {
    private final GraphMatchRepository matches;
    public GraphMatchService(GraphMatchRepository matches) { this.matches = matches; }
    public void recordGameResult(long id, GameResultRequest request) { matches.recordGameResult(id, request); }
    public List<MatchDetailsResponse> getAll() { return matches.findAll(); }
    public MatchDetailsResponse getById(long id) {
        return matches.findById(id).orElseThrow(() -> new ResourceNotFoundException("Match with id " + id + " not found."));
    }
}
