package com.gamehub.repository.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gamehub.entity.jpa.PlayerGameStats;
import com.gamehub.entity.jpa.PlayerGameStatsId;

public interface PlayerGameStatsRepository
        extends JpaRepository<PlayerGameStats, PlayerGameStatsId> {

    interface CombatTotals {
        Long getKills();
        Long getDeaths();
        Long getAssists();
    }

    @Query("""
            SELECT COALESCE(SUM(s.kills), 0) AS kills,
                   COALESCE(SUM(s.deaths), 0) AS deaths,
                   COALESCE(SUM(s.assists), 0) AS assists
            FROM PlayerGameStats s
            WHERE s.player.id = :playerId AND s.game.match.status = com.gamehub.enums.MatchStatus.COMPLETED
            """)
    CombatTotals findCombatTotals(@Param("playerId") Long playerId);

    List<PlayerGameStats> findByGame_Id(Long gameId);

    List<PlayerGameStats> findByPlayer_Id(Long playerId);

    List<PlayerGameStats> findByChampion_Id(Long championId);

    List<PlayerGameStats> findByTeam_Id(Long teamId);
}
