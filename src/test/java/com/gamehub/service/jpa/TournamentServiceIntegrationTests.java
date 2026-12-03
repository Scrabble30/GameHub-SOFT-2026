package com.gamehub.service.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import com.gamehub.dto.TournamentStandingResponse;
import com.gamehub.entity.jpa.Team;
import com.gamehub.entity.jpa.Tournament;
import com.gamehub.entity.jpa.TournamentTeam;
import com.gamehub.mapper.TournamentMapper;
import com.gamehub.mapper.VenueMapper;
import com.gamehub.repository.jpa.TeamRepository;
import com.gamehub.repository.jpa.TournamentRepository;
import com.gamehub.repository.jpa.TournamentTeamRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        MySqlTestConfiguration.class,
        TournamentService.class,
        TournamentMapper.class,
        VenueMapper.class
})
class TournamentServiceIntegrationTests {

    @Autowired
    private TournamentService tournamentService;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TournamentTeamRepository tournamentTeamRepository;

    private Tournament tournament;

    @BeforeEach
    void setUp() {
        tournament = tournamentRepository.saveAndFlush(
                TestEntities.tournament("Integration Cup"));

        Team teamA = teamRepository.saveAndFlush(
                TestEntities.team("Team Alpha", "ALP"));
        Team teamB = teamRepository.saveAndFlush(
                TestEntities.team("Team Beta", "BET"));

        tournamentTeamRepository.saveAndFlush(
                new TournamentTeam(tournament, teamA, LocalDateTime.now()));
        tournamentTeamRepository.saveAndFlush(
                new TournamentTeam(tournament, teamB, LocalDateTime.now()));
    }

    @Test
    void returnsStandingsForRegisteredTeams() {
        List<TournamentStandingResponse> standings =
                tournamentService.getTournamentStandings(tournament.getId());

        assertEquals(2, standings.size());
        assertTrue(standings.stream()
                .anyMatch(standing -> standing.teamName().equals("Team Alpha")));
    }
}
