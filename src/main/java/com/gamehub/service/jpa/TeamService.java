package com.gamehub.service.jpa;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.entity.jpa.Player;
import com.gamehub.entity.jpa.Team;
import com.gamehub.entity.jpa.TeamPlayer;
import com.gamehub.entity.jpa.TeamPlayerId;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.TeamMapper;
import com.gamehub.repository.jpa.PlayerRepository;
import com.gamehub.repository.jpa.TeamRepository;
import com.gamehub.specification.TeamSpecification;
import com.gamehub.repository.jpa.TeamPlayerRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TeamService {
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final TeamPlayerRepository teamPlayers;
    private final TeamMapper teamMapper;

    public TeamService(TeamRepository teamRepository, PlayerRepository playerRepository,
                       TeamPlayerRepository teamPlayers, TeamMapper mapper) {
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
        this.teamPlayers = teamPlayers;
        this.teamMapper = mapper;
    }

    // Save a new team; the database also enforces unique names.
    public TeamDto create(TeamRequestDto dto) {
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
    public TeamDto getById(Long id) {
        return teamMapper.toDto(findById(id));
    }

    // Return a filtered, sorted page of teams.
    public Page<TeamDto> getAll(TeamFilter filter, Pageable pageable) {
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
        Team team = findById(teamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player with id " + playerId + " not found."));

        if (teamPlayers.existsByTeam_IdAndPlayer_IdAndLeftAtIsNull(teamId, playerId)) {
            throw new ResourceConflictException("Player is already an active member of this team.");
        }

        LocalDateTime joinedAt = LocalDateTime.now().withNano(0);
        TeamPlayerId membershipId = new TeamPlayerId(teamId, playerId, joinedAt);
        while (teamPlayers.existsById(membershipId)) {
            joinedAt = joinedAt.plusSeconds(1);
            membershipId = new TeamPlayerId(teamId, playerId, joinedAt);
        }

        teamPlayers.save(new TeamPlayer(team, player, joinedAt, null));
        return new TeamPlayerHistory.Membership(player.getId(), player.getNickname(), joinedAt, null);
    }

    // Update the editable fields without changing the ID or creation date.
    public TeamDto update(Long id, TeamRequestDto dto) {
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