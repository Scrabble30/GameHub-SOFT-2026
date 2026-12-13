package com.gamehub.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import com.gamehub.entity.Match;
import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.TournamentTeam;
import com.gamehub.entity.Venue;
import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) 
// test database    
@Import(MySqlTestConfiguration.class)
class MatchRepositoryIntegrationTests {

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TournamentTeamRepository tournamentTeamRepository;

    @Autowired
    private MatchRepository matchRepository;

    @Test
    @DisplayName("TC-MATCH-01: findUpcomingWithVenue returns only eligible matches")
    void findUpcomingWithVenueReturnsOnlyEligibleMatches() {
        // Arrange
        LocalDateTime now = LocalDateTime.of(2026, 12, 9, 12, 0);

        // we create to venues, one with capacity 100 and one with 0 
        Venue venueWithCapacity = venueRepository.saveAndFlush(
                new Venue("Arena A", "Copenhagen", "DK", 100));
        Venue venueWithoutCapacity = venueRepository.saveAndFlush(
                new Venue("Arena B", "Aarhus", "DK", 0));

        Tournament tournament = tournamentRepository.saveAndFlush(
                TestEntities.tournament("Nordic Championship", venueWithCapacity));

        Tournament tournamentNoCapacity = tournamentRepository.saveAndFlush(
                TestEntities.tournament("Regional Qualifier", venueWithoutCapacity));

        Team teamA = teamRepository.saveAndFlush(TestEntities.team("Team Alpha", "ALP"));
        Team teamB = teamRepository.saveAndFlush(TestEntities.team("Team Beta", "BET"));

        // Register teams to both tournaments
        tournamentTeamRepository.saveAndFlush(new TournamentTeam(tournament, teamA, now));
        tournamentTeamRepository.saveAndFlush(new TournamentTeam(tournament, teamB, now));
        // (now) - is the date 
        tournamentTeamRepository.saveAndFlush(new TournamentTeam(tournamentNoCapacity, teamA, now));
        tournamentTeamRepository.saveAndFlush(new TournamentTeam(tournamentNoCapacity, teamB, now));

        // SCHEDULED: future
        // Eligible: venue with capacity 100
        Match eligibleMatch = matchRepository.saveAndFlush(new Match(
                tournament, teamA, teamB, MatchFormat.BO3,
                MatchStatus.SCHEDULED, now.plusHours(2)));

        // SCHEDULED: past
        // Eligible: venue with capacity 100
        matchRepository.saveAndFlush(new Match(
                tournament, teamA, teamB, MatchFormat.BO3,
                MatchStatus.SCHEDULED, now.minusHours(2)));
                

        // Ineligible: match is = COMPLETED, team A won
        Match completedMatch = new Match(
                tournament, teamA, teamB, MatchFormat.BO3,
                MatchStatus.SCHEDULED, now.plusHours(2));
        // Team A wins 
        completedMatch.finishOrContinue(teamA);
        matchRepository.saveAndFlush(completedMatch);

        // SCHEDULED: future
        // Eligible: venue with capacity 0
        matchRepository.saveAndFlush(new Match(
                tournamentNoCapacity, teamA, teamB, MatchFormat.BO3,
                MatchStatus.SCHEDULED, now.plusHours(2)));

        // Act
        // find all macthes that are scheduled in the future and have a venue with capacity
        List<Match> upcoming = matchRepository.findUpcomingWithVenue(now);

        // Assert
        assertEquals(1, upcoming.size());

        Match actual = upcoming.getFirst();
        assertEquals(eligibleMatch, actual);
        assertEquals("Arena A", actual.getTournament().getVenue().getName());
        assertEquals("Team Alpha", actual.getTeamA().getName());
    }
}
