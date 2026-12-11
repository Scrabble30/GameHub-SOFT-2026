package com.gamehub.jacoco.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.gamehub.dto.TournamentStandingResponse;
import com.gamehub.entity.Match;
import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.TournamentTeam;
import com.gamehub.enums.MatchStatus;
import com.gamehub.mapper.TournamentMapper;
import com.gamehub.repository.MatchRepository;
import com.gamehub.repository.TeamRepository;
import com.gamehub.repository.TournamentRepository;
import com.gamehub.repository.TournamentTeamRepository;
import com.gamehub.repository.VenueRepository;
import com.gamehub.service.TournamentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TournamentStandingsTest {
    @Mock TournamentRepository tournaments;
    @Mock TournamentTeamRepository registrations;
    @Mock TeamRepository teams;
    @Mock MatchRepository matches;
    @Mock TournamentMapper mapper;
    @Mock VenueRepository venues;
    @Mock Tournament tournament;
    @Mock Team teamA;
    @Mock Team teamB;
    @Mock Team teamC;
    @Mock TournamentTeam entryA;
    @Mock TournamentTeam entryB;
    @Mock TournamentTeam entryC;
    @Mock Match match;
    @Mock Match secondMatch;
    @Mock Match thirdMatch;
    private TournamentService service;

    @BeforeEach
    void setUp() {
        service = new TournamentService(tournaments, registrations, teams, matches, mapper, venues);
    }

    /* Check played matches, wins and losses and sort teams by wins.
       A team without matches has no win percentage.
       This could be an integration test because it uses the real WinRate logic. */
    @Test
    void countsResultsAndSortsByWins() {
        // Arrange
        // Set up three registered teams and one completed match.
        when(tournaments.findById(1L)).thenReturn(Optional.of(tournament));
        when(matches.findByTournament_IdAndStatus(1L, MatchStatus.COMPLETED)).thenReturn(List.of(match));
        when(registrations.findByTournament_IdOrderByTeam_NameAscTeam_IdAsc(1L)).thenReturn(List.of(entryB, entryA, entryC));
        when(entryA.getTeam()).thenReturn(teamA);
        when(entryB.getTeam()).thenReturn(teamB);
        when(entryC.getTeam()).thenReturn(teamC);
        arrangeTeam(teamA, 2L, "A");
        arrangeTeam(teamB, 3L, "B");
        arrangeTeam(teamC, 4L, "C");
        // Team A beats team B; team C has not played.
        arrangeCompletedMatch(match, teamA, teamB, teamA);

        // Act
        List<TournamentStandingResponse> result = service.getTournamentStandings(1L);

        // Assert
        // Team A won; team B lost; team C has not played.
        assertEquals(3, result.size());
        assertEquals("A", result.get(0).teamName());
        assertEquals(1L, result.get(0).matchesPlayed());
        assertEquals(1L, result.get(0).wins());
        assertEquals(0L, result.get(0).losses());
        assertEquals(new BigDecimal("100.00"), result.get(0).matchWinRate());
        assertEquals("B", result.get(1).teamName());
        assertEquals(1L, result.get(1).matchesPlayed());
        assertEquals(0L, result.get(1).wins());
        assertEquals(1L, result.get(1).losses());
        assertEquals(new BigDecimal("0.00"), result.get(1).matchWinRate());
        assertEquals("C", result.get(2).teamName());
        assertEquals(0L, result.get(2).matchesPlayed());
        assertEquals(0L, result.get(2).wins());
        assertEquals(0L, result.get(2).losses());
        assertNull(result.get(2).matchWinRate());
    }

    /* Check that teams with the same number of wins are sorted
       by their win percentages, with the highest first.
       This may be an integration test because it uses the real WinRate logic. */
    @Test
    void sortsEqualWinsByWinPercentage() {
        // Arrange
        // Set up two registered teams with one win each.
        when(tournaments.findById(1L)).thenReturn(Optional.of(tournament));
        when(matches.findByTournament_IdAndStatus(1L, MatchStatus.COMPLETED)).thenReturn(List.of(match, secondMatch, thirdMatch));
        when(registrations.findByTournament_IdOrderByTeam_NameAscTeam_IdAsc(1L)).thenReturn(List.of(entryA, entryB));
        when(entryA.getTeam()).thenReturn(teamA);
        when(entryB.getTeam()).thenReturn(teamB);
        arrangeTeam(teamA, 2L, "A");
        arrangeTeam(teamB, 3L, "B");
        when(teamC.getId()).thenReturn(4L);
        // Team A plays twice; team B plays once.
        arrangeCompletedMatch(match, teamA, teamC, teamA);
        arrangeCompletedMatch(secondMatch, teamB, teamC, teamB);
        arrangeCompletedMatch(thirdMatch, teamA, teamC, teamC);

        // Act
        List<TournamentStandingResponse> result = service.getTournamentStandings(1L);

        // Assert
        // Team B has the higher percentage and should be first.
        assertEquals(2, result.size());
        assertEquals("B", result.get(0).teamName());
        assertEquals(1L, result.get(0).matchesPlayed());
        assertEquals(1L, result.get(0).wins());
        assertEquals(new BigDecimal("100.00"), result.get(0).matchWinRate());
        assertEquals("A", result.get(1).teamName());
        assertEquals(2L, result.get(1).matchesPlayed());
        assertEquals(1L, result.get(1).wins());
        assertEquals(new BigDecimal("50.00"), result.get(1).matchWinRate());
    }

    // Arrange the ID and name returned by a mocked team.
    private void arrangeTeam(Team team, Long id, String name) {
        when(team.getId()).thenReturn(id);
        when(team.getName()).thenReturn(name);
    }

    // Arrange the two teams and winner returned by a mocked completed match.
    private void arrangeCompletedMatch(Match game, Team home, Team away, Team winner) {
        when(game.getTeamA()).thenReturn(home);
        when(game.getTeamB()).thenReturn(away);
        when(game.getWinnerTeam()).thenReturn(winner);
    }
}
