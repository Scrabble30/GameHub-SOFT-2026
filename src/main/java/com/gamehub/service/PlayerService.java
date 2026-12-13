package com.gamehub.service;

import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerStatisticsResponse;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.entity.Player;
import com.gamehub.entity.PlayerStatistics;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.PlayerMapper;
import com.gamehub.repository.PlayerRepository;
import com.gamehub.repository.PlayerGameStatsRepository;
import com.gamehub.repository.PlayerStatisticsRepository;
import com.gamehub.repository.TeamPlayerRepository;
import com.gamehub.specification.PlayerSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamPlayerRepository teamPlayerRepository;
    private final PlayerMapper playerMapper;
    private final PlayerStatisticsRepository playerStatisticsRepository;
    private final PlayerGameStatsRepository playerGameStatsRepository;

    public PlayerResponse create(PlayerRequest request) {
        if (playerRepository.existsByNickname(request.nickname())) {
            throw new ResourceConflictException("Player with nickname '" + request.nickname() + "' already exists.");
        }

        Player player = playerMapper.toEntity(request);
        Player savedPlayer = playerRepository.save(player);

        return playerMapper.toResponse(savedPlayer);
    }

    public PlayerResponse getById(Long id) {
        return playerMapper.toResponse(findById(id));
    }

    public PlayerResponse getByNickname(String nickname) {
        return playerMapper.toResponse(playerRepository.findByNicknameIgnoreCase(nickname)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + nickname)));
    }

    @Transactional(readOnly = true)
    public PlayerTeamHistory getTeamHistory(Long playerId) {
        Player player = findById(playerId);
        var memberships = teamPlayerRepository.findByPlayer_IdOrderById_JoinedAtAsc(playerId).stream()
                .map(membership -> new PlayerTeamHistory.Membership(
                        membership.getTeam().getId(),
                        membership.getTeam().getName(),
                        membership.getId().getJoinedAt(),
                        membership.getLeftAt()))
                .toList();
        return new PlayerTeamHistory(player.getId(), player.getNickname(), memberships);
    }

    public Page<PlayerResponse> getAll(PlayerFilter filter, Pageable pageable
    ) {
        Specification<Player> spec = Specification.unrestricted();

        if (filter.nickname() != null && !filter.nickname().isBlank()) {
            spec = spec.and(PlayerSpecification.nicknameContains(filter.nickname()));
        }

        return playerRepository.findAll(spec, pageable)
                .map(playerMapper::toResponse);
    }

    public PlayerResponse update(Long id, PlayerRequest request) {
        Player player = findById(id);

        if (!player.getNickname().equals(request.nickname()) && playerRepository.existsByNickname(request.nickname())) {
            throw new ResourceConflictException("Player with nickname '" + request.nickname() + "' already exists.");
        }

        player.setNickname(request.nickname());

        Player savedPlayer = playerRepository.save(player);
        return playerMapper.toResponse(savedPlayer);
    }

    public void deleteById(Long id) {
        playerRepository.delete(findById(id));
    }

    public PlayerStatisticsResponse getStatistics(Long playerId) {
        if (!playerRepository.existsById(playerId)) {
            throw new ResourceNotFoundException("Player with id " + playerId + " not found.");
        }

        PlayerStatistics stats = playerStatisticsRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No statistics available for player with id " + playerId + "."));

        var combat = playerGameStatsRepository.findCombatTotals(playerId);
        return new PlayerStatisticsResponse(
                //stats 
                stats.getPlayerId(),
                stats.getGamesPlayed(),
                stats.getWins(),
                stats.getLosses(),
                stats.getWinRate(),
                //combat 
                combat.getKills(),
                combat.getDeaths(),
                combat.getAssists(),
                stats.getUpdatedAt()
        );
    }

    private Player findById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player with id " + id + " not found."));
    }
}
