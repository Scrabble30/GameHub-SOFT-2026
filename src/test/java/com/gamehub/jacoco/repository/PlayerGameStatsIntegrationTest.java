package com.gamehub.jacoco.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.gamehub.entity.Champion;
import com.gamehub.entity.Game;
import com.gamehub.entity.Match;
import com.gamehub.entity.Player;
import com.gamehub.entity.PlayerGameStats;
import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.TournamentTeam;
import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;
import com.gamehub.repository.PlayerGameStatsRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MySqlTestConfiguration.class)
class PlayerGameStatsIntegrationTest {

    @Autowired private EntityManager entityManager;
    @Autowired private PlayerGameStatsRepository statistics;

    private Player player;
    private Team teamA;
    private Team teamB;
    private Tournament tournament;
    private Champion champion;

    @BeforeEach
    void createPlayerAndTournament() {
        player = TestEntities.player("TestPlayer");
        teamA = TestEntities.team("Team Alpha", "ALP");
        teamB = TestEntities.team("Team Beta", "BET");
        tournament = TestEntities.tournament("Test Cup");
        champion = new Champion("Test Champion", LocalDate.of(2020, 1, 1));

        entityManager.persist(player);
        entityManager.persist(teamA);
        entityManager.persist(teamB);
        entityManager.persist(tournament);
        entityManager.persist(champion);

        LocalDateTime registeredAt = LocalDateTime.of(2026, 1, 1, 10, 0);
        entityManager.persist(new TournamentTeam(tournament, teamA, registeredAt));
        entityManager.persist(new TournamentTeam(tournament, teamB, registeredAt));
    }

    /* Check that kills, deaths and assists from two completed matches are added together. */
    @Test
    void sumsStatisticsFromCompletedMatches() {
        // Arrange
        Match firstMatch = completedMatch();
        Match secondMatch = completedMatch();
        saveStatistics(firstMatch, 2, 1, 3);
        saveStatistics(secondMatch, 4, 2, 5);
        Long playerId = player.getId();
        entityManager.flush();
        entityManager.clear();

        // Act
        PlayerGameStatsRepository.CombatTotals result = statistics.findCombatTotals(playerId);

        // Assert
        assertEquals(6L, result.getKills());
        assertEquals(3L, result.getDeaths());
        assertEquals(8L, result.getAssists());
    }

    /* Check that statistics from an in-progress match are not included. */
    @Test
    void excludesStatisticsFromInProgressMatches() {
        // Arrange
        Match match = inProgressMatch();
        saveStatistics(match, 9, 2, 7);
        Long playerId = player.getId();
        entityManager.flush();
        entityManager.clear();

        // Act
        PlayerGameStatsRepository.CombatTotals result = statistics.findCombatTotals(playerId);

        // Assert
        assertEquals(0L, result.getKills());
        assertEquals(0L, result.getDeaths());
        assertEquals(0L, result.getAssists());
    }

    

    private Match completedMatch() {
        Match match = newMatch();
        match.finishOrContinue(teamA);
        entityManager.persist(match);
        return match;
    }

    private Match inProgressMatch() {
        Match match = newMatch();
        match.finishOrContinue(null);
        entityManager.persist(match);
        return match;
    }

    private Match newMatch() {
        return new Match(tournament, teamA, teamB, MatchFormat.BO3,
                MatchStatus.SCHEDULED, LocalDateTime.of(2026, 1, 10, 12, 0));
    }

    private void saveStatistics(Match match, int kills, int deaths, int assists) {
        Game game = new Game(match, 1, null, null, null, null);
        entityManager.persist(game);
        entityManager.persist(new PlayerGameStats(game, player, teamA, champion, kills, deaths, assists));
    }
}
