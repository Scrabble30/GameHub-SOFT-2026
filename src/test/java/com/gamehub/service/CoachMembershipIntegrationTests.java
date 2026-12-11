package com.gamehub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import com.gamehub.entity.Coach;
import com.gamehub.entity.Team;
import com.gamehub.repository.CoachRepository;
import com.gamehub.repository.TeamRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ MySqlTestConfiguration.class, MembershipService.class })
class CoachMembershipIntegrationTests {

    @Autowired private MembershipService membershipService;
    @Autowired private TeamRepository teams;
    @Autowired private CoachRepository coaches;
    @Autowired private EntityManager entities;
    @Autowired private JdbcTemplate database;

    private Team team;
    private Coach coach;
    private final LocalDateTime joinedAt = LocalDateTime.of(2026, 1, 1, 12, 0);
    private final LocalDateTime leftAt = LocalDateTime.of(2026, 2, 1, 12, 0);

    @BeforeEach
    void setUp() {
        team = teams.saveAndFlush(TestEntities.team("Coach Test Team", "CTT"));
        coach = coaches.saveAndFlush(new Coach("Test Coach Dave", "Coach Dave", "Denmark"));
    }

    // Checks that a new coach membership is saved with the expected end date.
    @Test
    void savesNewCoachMembership() {
        // Arrange
        Long teamId = team.getId();
        Long coachId = coach.getId();

        // Act
        membershipService.saveCoach(teamId, coachId, joinedAt, leftAt);

        // Assert
        entities.flush();
        LocalDateTime savedEnd = database.queryForObject(
                "SELECT left_at FROM team_coaches WHERE team_id = ? AND coach_id = ? AND joined_at = ?",
                LocalDateTime.class, teamId, coachId, joinedAt);
        assertEquals(leftAt, savedEnd);
    }

    // Checks that saving the same period again updates its end date.
    @Test
    void updatesExistingCoachMembership() {
        // Arrange
        Long teamId = team.getId();
        Long coachId = coach.getId();
        LocalDateTime newEnd = leftAt.plusDays(1);
        database.update("INSERT INTO team_coaches (team_id, coach_id, joined_at, left_at) VALUES (?, ?, ?, ?)",
                teamId, coachId, joinedAt, leftAt);

        // Act
        membershipService.saveCoach(teamId, coachId, joinedAt, newEnd);

        // Assert
        entities.flush();
        LocalDateTime savedEnd = database.queryForObject(
                "SELECT left_at FROM team_coaches WHERE team_id = ? AND coach_id = ? AND joined_at = ?",
                LocalDateTime.class, teamId, coachId, joinedAt);
        assertEquals(newEnd, savedEnd);
    }
}
