package com.gamehub.service.jpa;

import java.util.List;

import com.gamehub.dto.TeamWinRateResponse;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.MatchRepository;
import com.gamehub.repository.jpa.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TeamStatisticsService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;

    private final JdbcTemplate jdbcTemplate;

    public List<PlayerStatistics> getStatistics(Long playerId, Long teamId) {
        Integer membershipCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM team_players
                WHERE player_id = ? AND team_id = ? AND left_at IS NULL
                """, Integer.class, playerId, teamId);
        if (membershipCount == null || membershipCount == 0) {
            throw new ResourceNotFoundException("Player is not an active member of this team");
        }

        return jdbcTemplate.query("""
                SELECT p.id, p.nickname, COUNT(s.game_id) AS games_played,
                       AVG(s.kills) AS avg_kills, AVG(s.deaths) AS avg_deaths,
                       AVG(s.assists) AS avg_assists
                FROM players p
                JOIN (SELECT DISTINCT player_id FROM team_players
                      WHERE team_id = ? AND left_at IS NULL) members ON members.player_id = p.id
                LEFT JOIN player_game_stats s ON s.player_id = p.id AND s.team_id = ?
                GROUP BY p.id, p.nickname
                ORDER BY p.id
                """, (rs, rowNum) -> new PlayerStatistics(
                rs.getLong("id"), rs.getString("nickname"), rs.getLong("games_played"),
                rs.getObject("avg_kills", Double.class), rs.getObject("avg_deaths", Double.class),
                rs.getObject("avg_assists", Double.class)), teamId, teamId);
    }

    @Transactional(readOnly = true)
    public TeamWinRateResponse getTeamWinRate(Long teamId) {
        if (!teamRepository.existsById(teamId)) {
            throw new ResourceNotFoundException("Team not found.");
        }

        long matchesPlayed = matchRepository.countCompletedMatches(teamId);
        long matchesWon = matchRepository.countCompletedMatchWins(teamId);

        return new TeamWinRateResponse(
                matchesWon,
                matchesPlayed,
                new WinRate(matchesWon, matchesPlayed).percentage());
    }

    public record PlayerStatistics(Long playerId, String nickname, long gamesPlayed,
            Double averageKills, Double averageDeaths, Double averageAssists) {
    }
}
