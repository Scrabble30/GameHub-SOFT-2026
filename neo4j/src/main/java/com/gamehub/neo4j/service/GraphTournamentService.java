package com.gamehub.neo4j.service;

import com.gamehub.neo4j.repository.GraphTournamentRepository;

import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.MatchResponse;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import com.gamehub.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class GraphTournamentService {
    private final GraphTournamentRepository tournaments;
    public GraphTournamentService(GraphTournamentRepository tournaments) {
        this.tournaments = tournaments;
    }
    private void validate(TournamentRequest request) {
        if (request.name() == null || request.name().isBlank() || request.name().length() > 200)
            throw new BusinessValidationException("A tournament name of at most 200 characters is required.");
        if (request.endDate() != null && (request.startDate() == null || request.endDate().isBefore(request.startDate())))
            throw new BusinessValidationException("End date requires a start date and cannot be before it.");
    }
    public TournamentResponse create(TournamentRequest request) { validate(request); return tournaments.create(request); }
    public TournamentResponse update(long id, TournamentRequest request) { validate(request); return tournaments.update(id,request); }
    public void delete(long id) {
        tournaments.delete(id);
    }
    public MatchResponse scheduleMatch(long id, MatchRequest request) {
        return tournaments.scheduleMatch(id, request);
    }
    public TournamentTeamResponse registerTeam(long id, long teamId) {
        return tournaments.registerTeam(id, teamId);
    }
    public TournamentResponse getById(long id) {
        return tournaments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tournament with id " + id + " not found."));
    }
    public Page<TournamentResponse> getAll(TournamentFilter filter, Pageable pageable) {
        return tournaments.findAll(filter,pageable);
    }
    public List<TournamentStandingResponse> getStandings(long id) {
        getById(id);
        return tournaments.standings(id);
    }
}
