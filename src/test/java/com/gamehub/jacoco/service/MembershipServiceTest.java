package com.gamehub.jacoco.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import com.gamehub.entity.Player;
import com.gamehub.entity.Team;
import com.gamehub.entity.TeamPlayer;
import com.gamehub.entity.TeamPlayerId;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.repository.TeamCoachRepository;
import com.gamehub.repository.TeamPlayerRepository;
import com.gamehub.service.MembershipService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MembershipServiceTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 1, 1, 12, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 2, 1, 12, 0);
    @Mock EntityManager entities;
    @Mock TeamPlayerRepository players;
    @Mock TeamCoachRepository coaches;
    @Mock Player player;
    @Mock Team team;
    @Mock TeamPlayer existingPeriod;
    @Mock TeamPlayerId existingId;
    @Mock TeamPlayer savedPeriod;

    /* Check that a valid membership is passed to the player repository
       with the correct team, player, start and end dates. */
    @Test
    void savesValidMembership() {
        // Arrange
        MembershipService service = new MembershipService(entities, players, coaches);
        // The player and team exist, and the player has no previous periods.
        arrangePlayerAndTeam();
        when(players.findByTeam_IdAndPlayer_Id(1L, 2L)).thenReturn(List.of());
        when(players.save(any(TeamPlayer.class))).thenReturn(savedPeriod);
        // Capture the values used to create the membership.
        List<List<?>> constructorArguments = new java.util.ArrayList<>();
        try (MockedConstruction<TeamPlayer> created = Mockito.mockConstruction(TeamPlayer.class,
                (membership, context) -> constructorArguments.add(context.arguments()))) {

            // Act
            TeamPlayer result = service.savePlayer(1L, 2L, START, END);

            // Assert
            assertSame(savedPeriod, result);
            assertEquals(List.of(team, player, START, END), constructorArguments.getFirst());
            verify(players).save(created.constructed().getFirst());
        }
    }

    /* Check that a new period can start exactly when the previous one ends.
       The two periods touch but do not overlap. */
    @Test
    void acceptsMembershipStartingWhenPreviousOneEnds() {
        // Arrange
        MembershipService service = new MembershipService(entities, players, coaches);
        // The player has a previous period from START to END.
        arrangePlayerAndTeam();
        arrangeExistingMembership(START, END);
        // Capture the new period so its dates can be checked.
        when(players.save(any(TeamPlayer.class))).thenReturn(savedPeriod);
        List<List<?>> constructorArguments = new java.util.ArrayList<>();
        try (MockedConstruction<TeamPlayer> created = Mockito.mockConstruction(TeamPlayer.class,
                (membership, context) -> constructorArguments.add(context.arguments()))) {

            // Act
            TeamPlayer result = service.savePlayer(1L, 2L, END, END.plusDays(1));

            // Assert
            assertSame(savedPeriod, result);
            assertEquals(List.of(team, player, END, END.plusDays(1)), constructorArguments.getFirst());
            verify(players).save(created.constructed().getFirst());
        }
    }

    /* Check that missing, reversed or equal dates are rejected,
       as well as times with fractional seconds; no membership is saved. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPeriods")
    void rejectsInvalidDates(String scenario, LocalDateTime start, LocalDateTime end, String message) {
        // Arrange
        MembershipService service = new MembershipService(entities, players, coaches);

        // Act
        BusinessValidationException error = assertThrows(BusinessValidationException.class, () -> service.savePlayer(1L, 2L, start, end));

        // Assert
        assertEquals(message, error.getMessage());
        verify(players, never()).save(any(TeamPlayer.class));
    }

    /* Check that overlapping periods for the same player and team are rejected
       and that the new membership is not saved. */
    @Test
    void rejectsOverlappingMemberships() {
        // Arrange
        MembershipService service = new MembershipService(entities, players, coaches);
        // The player and team exist.
        arrangePlayerAndTeam();
        // The existing period runs from START to END.
        arrangeExistingMembership(START, END);

        // Act
        // Try a new period that starts before the existing one ends.
        BusinessValidationException error = assertThrows(BusinessValidationException.class, () -> service.savePlayer(1L, 2L, START.plusDays(1), END.plusDays(1)));

        // Assert
        assertEquals("Membership periods overlap.", error.getMessage());
        verify(players, never()).save(any(TeamPlayer.class));
    }

    /* Check that a player already active on the team cannot join it again. */
    @Test
    void rejectsDuplicateActiveMembership() {
        // Arrange
        MembershipService service = new MembershipService(entities, players, coaches);
        when(entities.find(Player.class, 2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(player);
        when(players.existsByTeam_IdAndPlayer_IdAndLeftAtIsNull(1L, 2L)).thenReturn(true);

        // Act
        ResourceConflictException error = assertThrows(ResourceConflictException.class, () -> service.joinPlayer(1L, 2L));

        // Assert
        assertEquals("Player is already an active member of this team.", error.getMessage());
        verify(players, never()).save(any(TeamPlayer.class));
    }

    // Arrange the mocked player and team used by membership tests.
    private void arrangePlayerAndTeam() {
        when(entities.find(Player.class, 2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(player);
        when(entities.find(Team.class, 1L)).thenReturn(team);
        when(player.getId()).thenReturn(2L);
    }

    // Arrange one existing membership with the given dates.
    private void arrangeExistingMembership(LocalDateTime start, LocalDateTime end) {
        when(players.findByTeam_IdAndPlayer_Id(1L, 2L)).thenReturn(List.of(existingPeriod));
        when(existingPeriod.getId()).thenReturn(existingId);
        when(existingId.getJoinedAt()).thenReturn(start);
        when(existingPeriod.getLeftAt()).thenReturn(end);
    }

    static Stream<Arguments> invalidPeriods() {
        return Stream.of(
                arguments("missing start", null, END, "A membership needs a start and an optional later end."),
                arguments("end before start", END, START, "A membership needs a start and an optional later end."),
                arguments("end equals start", START, START, "A membership needs a start and an optional later end."),
                arguments("start has fractional seconds", START.plusNanos(1), END, "Membership times use whole seconds."),
                arguments("end has fractional seconds", START, END.plusNanos(1), "Membership times use whole seconds."));
    }
}
