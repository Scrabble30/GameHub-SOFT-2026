package com.gamehub.service;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamPlayerHistory;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.entity.jpa.Team;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.TeamMapper;
import com.gamehub.repository.jpa.TeamRepository;
import com.gamehub.specification.TeamSpecification;
import com.gamehub.repository.jpa.TeamPlayerRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamService {
    private final TeamRepository teamRepository;
    private final TeamPlayerRepository teamPlayers;
    private final TeamMapper teamMapper;

    public TeamService(TeamRepository teamRepository, TeamPlayerRepository teamPlayers, TeamMapper mapper) {
        this.teamRepository = teamRepository;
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
      // Convert all stored teams to API responses.
    public List<TeamDto> getAll() {
        return teams.findAll().stream().map(mapper::toDto).toList();
    }
}