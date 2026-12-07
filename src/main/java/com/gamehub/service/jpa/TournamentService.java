package com.gamehub.service.jpa;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import java.util.ArrayList;
import java.util.Comparator;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.MatchResponse;
import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.entity.jpa.Match;
import com.gamehub.entity.jpa.Team;
import com.gamehub.entity.jpa.Tournament;
import com.gamehub.entity.jpa.TournamentTeam;
import com.gamehub.entity.jpa.Venue;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.TournamentMapper;
import com.gamehub.repository.jpa.MatchRepository;
import com.gamehub.repository.jpa.TeamRepository;
import com.gamehub.repository.jpa.TournamentRepository;
import com.gamehub.repository.jpa.TournamentTeamRepository;
import com.gamehub.repository.jpa.VenueRepository;
import com.gamehub.specification.TournamentSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final TournamentTeamRepository tournamentTeamRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final TournamentMapper tournamentMapper;
    private final VenueRepository venueRepository;

    public TournamentResponse createTournament(TournamentRequest request) {
                validateTournamentDates(request);

        Tournament tournament = tournamentMapper.toEntity(request);
        tournament.setVenue(resolveVenue(request.venueId()));
        Tournament savedTournament = tournamentRepository.save(tournament);

        return tournamentMapper.toResponse(savedTournament);
    }

    public TournamentResponse getTournamentById(Long id) {

        return tournamentMapper.toResponse(getTournamentOrThrow(id));
    }

        public TournamentResponse updateTournament(Long id, TournamentRequest request) {
                validateTournamentDates(request);
                Tournament tournament = getTournamentOrThrow(id);
                tournament.setName(request.name().trim());
                tournament.setStartDate(request.startDate());
                tournament.setEndDate(request.endDate());
                tournament.setVenue(resolveVenue(request.venueId()));
                return tournamentMapper.toResponse(tournamentRepository.saveAndFlush(tournament));
        }

        public void deleteTournament(Long id) {
                Tournament tournament = getTournamentOrThrow(id);
                try {
                        tournamentRepository.delete(tournament);
                        tournamentRepository.flush();
                } catch (DataIntegrityViolationException exception) {
                        throw new ResourceConflictException(
                                        "The tournament cannot be deleted because it has registered teams or matches.");
                }
        }

    public Page<TournamentResponse> getAllTournaments(TournamentFilter filter, Pageable pageable) {

        Specification<Tournament> spec = Specification.unrestricted();

        if (filter.name() != null && !filter.name().isBlank()) {
            spec = spec.and(TournamentSpecification.nameContains(filter.name()));
        }

        if (filter.startDateGte() != null) {
            spec = spec.and(TournamentSpecification.startDateGte(filter.startDateGte()));
        }

                Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                        Sort.by(Sort.Direction.ASC, "id"));
                return tournamentRepository.findAll(spec, sortedPage)
                .map(tournamentMapper::toResponse);
    }

    public TournamentTeamResponse registerTeam(Long tournamentId, Long teamId) {

        var tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tournament with id " + tournamentId + " not found."));

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team with id " + teamId + " not found."));

        if (tournamentTeamRepository
                .existsByTournament_IdAndTeam_Id(tournamentId, teamId)) {
            throw new ResourceConflictException(
                    "Team is already registered");
        }

        TournamentTeam registration = new TournamentTeam(
                tournament,
                team,
                LocalDateTime.now());

        TournamentTeam savedRegistration = tournamentTeamRepository.save(registration);

        return new TournamentTeamResponse(
                tournament.getId(),
                tournament.getName(),
                team.getId(),
                team.getName(),
                savedRegistration.getRegisteredAt());
    }

    public MatchResponse scheduleMatch(Long tournamentId, MatchRequest request) {

        // Find tournament
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tournament with id " + tournamentId + " not found."));

        // Prevent a team from playing against itself
        if (request.teamAId().equals(request.teamBId())) {
            throw new BusinessValidationException(
                    "A team cannot play against itself");
        }

        // Find both teams
        Team teamA = teamRepository.findById(request.teamAId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team A with id " + request.teamAId() + " not found."));

        Team teamB = teamRepository.findById(request.teamBId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team B with id " + request.teamBId() + " not found."));

        // Check that both teams are registered in the tournament
        if (!tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                tournamentId, teamA.getId())) {
            throw new BusinessValidationException(
                    "Team A is not registered in this tournament");
        }

        if (!tournamentTeamRepository.existsByTournament_IdAndTeam_Id(
                tournamentId, teamB.getId())) {
            throw new BusinessValidationException(
                    "Team B is not registered in this tournament");
        }

        // Create match
        Match match = new Match(
                tournament,
                teamA,
                teamB,
                request.format(),
                MatchStatus.SCHEDULED,
                request.scheduledAt());

        Match savedMatch = matchRepository.save(match);

        return new MatchResponse(
                savedMatch.getId(),
                tournament.getId(),
                teamA.getId(),
                teamA.getName(),
                teamB.getId(),
                teamB.getName(),
                savedMatch.getFormat(),
                savedMatch.getStatus(),
                savedMatch.getScheduledAt());
    }

    @Transactional(readOnly = true)
    public List<TournamentStandingResponse> getTournamentStandings(Long tournamentId) {
        getTournamentOrThrow(tournamentId);
        var matches = matchRepository.findByTournament_IdAndStatus(tournamentId, MatchStatus.COMPLETED);
        var rows = new ArrayList<TournamentStandingResponse>();
        // Fetch teams in database name/id order to preserve the tie-break for equal results.
        for (var entry : tournamentTeamRepository.findByTournament_IdOrderByTeam_NameAscTeam_IdAsc(tournamentId)) {
            Team team = entry.getTeam();
            long played = 0;
            long won = 0;
            for (Match match : matches) {
                if (participated(team, match)) {
                    played++;
                    if (team.getId().equals(match.getWinnerTeam().getId())) {
                        won++;
                    }
                }
            }
            long losses = played - won;
            BigDecimal winRate = new WinRate(won, played).percentage();
            rows.add(new TournamentStandingResponse(team.getId(), team.getName(), played, won,
                    losses, winRate));
        }
        rows.sort(Comparator.comparing(TournamentStandingResponse::wins).reversed()
                .thenComparing(TournamentStandingResponse::matchWinRate, Comparator.nullsLast(Comparator.reverseOrder())));
        return rows;
    }

    private boolean participated(Team team, Match match) {
        return team.getId().equals(match.getTeamA().getId())
                || team.getId().equals(match.getTeamB().getId());
    }

    private Tournament getTournamentOrThrow(Long id) {

        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament with id " + id + " not found."));
    }

    private Venue resolveVenue(Long venueId) {
        if (venueId == null) {
            return null;
        }

        return venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Venue with id " + venueId + " not found."));
    }

        private void validateTournamentDates(TournamentRequest request) {
                if (request.startDate() != null && request.endDate() != null
                                && request.endDate().isBefore(request.startDate())) {
                        throw new BusinessValidationException("End date cannot be before start date");
                }
        }
}
