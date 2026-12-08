package com.gamehub.service;

import com.gamehub.dto.TeamResponse;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamRequest;
import com.gamehub.entity.Team;
import com.gamehub.entity.TeamPlayer;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.TeamMapper;
import com.gamehub.repository.TeamRepository;
import com.gamehub.specification.TeamSpecification;
import com.gamehub.repository.TeamPlayerRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class TeamService {
    private final TeamRepository teamRepository;
    private final MembershipService memberships;
    private final TeamPlayerRepository teamPlayers;
    private final TeamMapper teamMapper;

    public TeamService(TeamRepository teamRepository, MembershipService memberships,
                       TeamPlayerRepository teamPlayers, TeamMapper mapper) {
        this.teamRepository = teamRepository;
        this.memberships = memberships;
        this.teamPlayers = teamPlayers;
        this.teamMapper = mapper;
    }

    // Save a new team; the database also enforces unique names.
    public TeamResponse create(TeamRequest dto) {
        String name = dto.name().trim();
        if (teamRepository.existsByName(name)) {
            throw new ResourceConflictException("A team with this name already exists.");
        }
        try {
            return teamMapper.toDto(teamRepository.saveAndFlush(teamMapper.toEntity(dto)));
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceConflictException("The team could not be saved; the name may already exist.");
        }
    }

    // Fetch one team or report that it is missing.
    public TeamResponse getById(Long id) {
        return teamMapper.toDto(findById(id));
    }

    // Return a filtered, sorted page of teams.
    public Page<TeamResponse> getAll(TeamFilter filter, Pageable pageable) {
        Specification<Team> spec = Specification.unrestricted();

        if (filter.name() != null && !filter.name().isBlank()) {
            spec = spec.and(TeamSpecification.nameContains(filter.name()));
        }

        if (filter.shortName() != null && !filter.shortName().isBlank()) {
            spec = spec.and(TeamSpecification.shortNameContains(filter.shortName()));
        }

        return teamRepository.findAll(spec, pageable).map(teamMapper::toDto);
    }
    @Transactional(readOnly = true)
    public TeamPlayerHistory getPlayerHistory(Long teamId) {
        Team team = findById(teamId);
        var players = teamPlayers.findByTeam_IdOrderById_JoinedAtAsc(teamId).stream()
                .map(membership -> new TeamPlayerHistory.Membership(
                        membership.getPlayer().getId(),
                        membership.getPlayer().getNickname(),
                        membership.getId().getJoinedAt(),
                        membership.getLeftAt()))
                .toList();
        return new TeamPlayerHistory(team.getId(), team.getName(), players);
    }

    @Transactional
    public TeamPlayerHistory.Membership addPlayer(Long teamId, Long playerId) {
        TeamPlayer period = memberships.joinPlayer(teamId, playerId);
        return new TeamPlayerHistory.Membership(playerId, period.getPlayer().getNickname(),
                period.getId().getJoinedAt(), period.getLeftAt());
    }

    // Update the editable fields without changing the ID or creation date.
    public TeamResponse update(Long id, TeamRequest dto) {
        Team team = findById(id);
        String name = dto.name().trim();
        if (teamRepository.existsByNameAndIdNot(name, id)) {
            throw new ResourceConflictException("A team with this name already exists.");
        }
        team.setName(name);
        team.setShortName(dto.shortName());
        try {
            return teamMapper.toDto(teamRepository.saveAndFlush(team));
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceConflictException("The team could not be saved; the name may already exist.");
        }
    }

    // A team referenced by other records cannot be deleted.
    public void deleteById(Long id) {
        Team team = findById(id);
        try {
            teamRepository.delete(team);
            teamRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceConflictException("The team cannot be deleted because it is in use.");
        }
    }

    private Team findById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team with id " + id + " not found."));
    }
}