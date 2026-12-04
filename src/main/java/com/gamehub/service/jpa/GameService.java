package com.gamehub.service.jpa;

import java.util.List;

import com.gamehub.dto.PlayerGameItemResponse;
import com.gamehub.dto.PlayerGameStatsResponse;
import com.gamehub.entity.jpa.Game;
import com.gamehub.entity.jpa.Player;
import com.gamehub.entity.jpa.PlayerGameStats;
import com.gamehub.entity.jpa.PlayerGameStatsId;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.GameRepository;
import com.gamehub.repository.jpa.PlayerGameStatsRepository;
import com.gamehub.repository.jpa.PlayerRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final PlayerGameStatsRepository playerGameStatsRepository;
    private final JdbcTemplate jdbcTemplate;

    public GameService(GameRepository gameRepository, PlayerRepository playerRepository,
                       PlayerGameStatsRepository playerGameStatsRepository, JdbcTemplate jdbcTemplate) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.playerGameStatsRepository = playerGameStatsRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public PlayerGameStatsResponse getPlayerStats(Long gameId, Long playerId) {
        Game game = findGame(gameId);
        Player player = findPlayer(playerId);
        PlayerGameStats stats = playerGameStatsRepository.findById(new PlayerGameStatsId(gameId, playerId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Statistics for player " + playerId + " in game " + gameId + " not found."));

        return new PlayerGameStatsResponse(
                game.getId(), player.getId(), player.getNickname(),
                stats.getTeam().getId(), stats.getTeam().getName(),
                stats.getChampion().getId(), stats.getChampion().getName(),
                stats.getKills(), stats.getDeaths(), stats.getAssists());
    }

    @Transactional(readOnly = true)
    public List<PlayerGameItemResponse> getPlayerItems(Long gameId, Long playerId) {
        findGame(gameId);
        findPlayer(playerId);
        if (!playerGameStatsRepository.existsById(new PlayerGameStatsId(gameId, playerId))) {
            throw new ResourceNotFoundException(
                    "Player " + playerId + " has no statistics recorded for game " + gameId + ".");
        }

        return jdbcTemplate.query("""
                SELECT pgi.game_id, pgi.player_id, pgi.item_slot,
                       i.id AS item_id, i.external_item_id, i.name AS item_name,
                       i.description, i.gold_cost
                FROM player_game_items pgi
                JOIN items i ON i.id = pgi.item_id
                WHERE pgi.game_id = ? AND pgi.player_id = ?
                ORDER BY pgi.item_slot
                """, (rs, rowNum) -> new PlayerGameItemResponse(
                rs.getLong("game_id"),
                rs.getLong("player_id"),
                rs.getInt("item_slot"),
                rs.getLong("item_id"),
                rs.getObject("external_item_id", Long.class),
                rs.getString("item_name"),
                rs.getString("description"),
                rs.getLong("gold_cost")), gameId, playerId);
    }

    private Game findGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Game with id " + gameId + " not found."));
    }

    private Player findPlayer(Long playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player with id " + playerId + " not found."));
    }
}