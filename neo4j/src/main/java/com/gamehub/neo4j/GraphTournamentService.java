package com.gamehub.neo4j;

import com.gamehub.dto.TournamentFilter;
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
    public GraphTournamentService(GraphTournamentRepository tournaments) { this.tournaments = tournaments; }
    public TournamentResponse getById(long id) {
        return tournaments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tournament with id " + id + " not found."));
    }
    public Page<TournamentResponse> getAll(TournamentFilter filter, Pageable pageable) { return tournaments.findAll(filter,pageable); }
    public List<TournamentStandingResponse> getStandings(long id) {
        getById(id);
        return tournaments.standings(id);
    }
}
