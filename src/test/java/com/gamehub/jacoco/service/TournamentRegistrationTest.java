package com.gamehub.jacoco.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.TournamentTeam;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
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
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TournamentRegistrationTest {
    @Mock TournamentRepository tournaments;
    @Mock TournamentTeamRepository registrations;
    @Mock TeamRepository teams;
    @Mock MatchRepository matches;
    @Mock TournamentMapper mapper;
    @Mock VenueRepository venues;
    @Mock Tournament tournament;
    @Mock Team team;
    @Mock TournamentTeam savedRegistration;
    private TournamentService service;

    @BeforeEach
    void setUp() {
        service = new TournamentService(tournaments, registrations, teams, matches, mapper, venues);
    }

    /* Check that a team can be registered in a tournament
       and that the returned registration contains the expected details. */
    @Test
    void registersTeamInTournament() {
        // Arrange
        LocalDateTime registeredAt = LocalDateTime.of(2026, 12, 1, 10, 0);
        // The tournament and team exist and the team is not registered.
        arrangeExistingTournamentAndTeam();
        when(registrations.existsByTournament_IdAndTeam_Id(1L, 2L)).thenReturn(false);
        when(registrations.save(any(TournamentTeam.class))).thenReturn(savedRegistration);
        // Supply the details used in the response.
        when(tournament.getId()).thenReturn(1L);
        when(tournament.getName()).thenReturn("Cup");
        when(team.getId()).thenReturn(2L);
        when(team.getName()).thenReturn("Team A");
        when(savedRegistration.getRegisteredAt()).thenReturn(registeredAt);
        // Capture which tournament and team are used for registration.
        List<List<?>> constructorArguments = new ArrayList<>();
        try (MockedConstruction<TournamentTeam> created = Mockito.mockConstruction(TournamentTeam.class,
                (registration, context) -> constructorArguments.add(context.arguments()))) {

            // Act
            TournamentTeamResponse result = service.registerTeam(1L, 2L);

            // Assert
            assertEquals(1L, result.tournamentId());
            assertEquals("Cup", result.tournamentName());
            assertEquals(2L, result.teamId());
            assertEquals("Team A", result.teamName());
            assertEquals(registeredAt, result.registeredAt());
            assertSame(tournament, constructorArguments.getFirst().get(0));
            assertSame(team, constructorArguments.getFirst().get(1));
            verify(registrations).save(created.constructed().getFirst());
        }
    }

    /* Check that an already registered team cannot be registered again.
       No new registration should be saved. */
    @Test
    void rejectsAlreadyRegisteredTeam() {
        // Arrange
        arrangeExistingTournamentAndTeam();
        when(registrations.existsByTournament_IdAndTeam_Id(1L, 2L)).thenReturn(true);

        // Act
        ResourceConflictException error = assertThrows(ResourceConflictException.class, () -> service.registerTeam(1L, 2L));

        // Assert
        assertEquals("Team is already registered", error.getMessage());
        verify(registrations, never()).save(any(TournamentTeam.class));
    }

    /* Check that an unknown tournament causes a not-found error
       and that no team registration is saved. */
    @Test
    void rejectsUnknownTournament() {
        // Arrange
        when(tournaments.findById(1L)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException error = assertThrows(ResourceNotFoundException.class, () -> service.registerTeam(1L, 2L));

        // Assert
        assertEquals("Tournament with id 1 not found.", error.getMessage());
        verify(registrations, never()).save(any(TournamentTeam.class));
    }

    /* Check that an unknown team causes a not-found error
       and that no registration is saved. */
    @Test
    void rejectsUnknownTeam() {
        // Arrange
        when(tournaments.findById(1L)).thenReturn(Optional.of(tournament));
        when(teams.findById(2L)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException error = assertThrows(ResourceNotFoundException.class, () -> service.registerTeam(1L, 2L));

        // Assert
        assertEquals("Team with id 2 not found.", error.getMessage());
        verify(registrations, never()).save(any(TournamentTeam.class));
    }

    // Arrange the mocked tournament and team used for registration.
    private void arrangeExistingTournamentAndTeam() {
        when(tournaments.findById(1L)).thenReturn(Optional.of(tournament));
        when(teams.findById(2L)).thenReturn(Optional.of(team));
    }
}
