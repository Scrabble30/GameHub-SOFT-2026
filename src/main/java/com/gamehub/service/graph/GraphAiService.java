package com.gamehub.service.graph;

import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.graph.GraphAiRepository;

import org.springframework.stereotype.Service;

@Service
public class GraphAiService {
    private final GraphAiRepository analyses;
    public GraphAiService(GraphAiRepository analyses) {
        this.analyses = analyses;
    }

    public GraphAiRepository.SavedAnalysis getAnalysis(long playerId, long teamId) {
        return analyses.find(playerId, teamId)
            .orElseThrow(() -> new ResourceNotFoundException("No saved analysis for this player and team"));
    }
}
