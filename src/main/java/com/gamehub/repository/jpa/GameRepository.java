package com.gamehub.repository.jpa;

import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.Game;

public interface GameRepository extends JpaRepository<Game, Long> {

    List<Game> findByMatch_Id(Long matchId);

    Optional<Game> findByMatch_IdAndGameNumber(
            Long matchId,
            Integer gameNumber
    );

    boolean existsByMatch_IdAndGameNumber(
            Long matchId,
            Integer gameNumber
    );

    List<Game> findByMatch_IdOrderByGameNumber(Long matchId);

    @Query("""
            select g.winnerTeam.id from Game g where g.endedAt is not null and g.winnerTeam is not null
            and g.match.status in (com.gamehub.enums.MatchStatus.IN_PROGRESS, com.gamehub.enums.MatchStatus.COMPLETED)
            and (g.match.teamA.id = :teamId or g.match.teamB.id = :teamId)
            """)
    List<Long> completedGameWinners(Long teamId);
}
