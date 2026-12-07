package com.gamehub.repository.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.Match;
import com.gamehub.enums.MatchStatus;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByTournament_Id(Long tournamentId);

    List<Match> findByTeamA_IdOrTeamB_Id(Long teamAId, Long teamBId);

    List<Match> findByStatus(MatchStatus status);

    @Query("""
            select m from Match m join fetch m.tournament t join fetch t.venue v
            join fetch m.teamA join fetch m.teamB
            where m.status = com.gamehub.enums.MatchStatus.SCHEDULED
            and m.scheduledAt > :now and v.capacity > 0 order by m.scheduledAt, m.id
            """)
    List<Match> upcomingWithVenue(LocalDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Match m where m.id = :id")
    Optional<Match> lockById(Long id);

    List<Match> findByTournament_IdAndStatus(Long tournamentId, MatchStatus status);

    @Query("""
            select count(m) from Match m
            where m.status = com.gamehub.enums.MatchStatus.COMPLETED
            and (m.teamA.id = :teamId or m.teamB.id = :teamId)
            """)
    long countCompletedMatches(Long teamId);

    @Query("""
            select count(m) from Match m
            where m.status = com.gamehub.enums.MatchStatus.COMPLETED
            and m.winnerTeam.id = :teamId
            """)
    long countCompletedMatchWins(Long teamId);
}
