package com.gamehub.jacoco.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.PlayerMapper;
import com.gamehub.repository.PlayerGameStatsRepository;
import com.gamehub.repository.PlayerRepository;
import com.gamehub.repository.PlayerStatisticsRepository;
import com.gamehub.repository.TeamPlayerRepository;
import com.gamehub.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlayerStatisticsTest {
    @Mock PlayerRepository players;
    @Mock TeamPlayerRepository memberships;
    @Mock PlayerMapper mapper;
    @Mock PlayerStatisticsRepository statistics;
    @Mock PlayerGameStatsRepository combat;

    /* Check that an unknown player ID causes a not-found error.
       No statistics are requested for that player. */
    @Test
    void unknownPlayerCannotHaveStatistics() {
        // Arrange
        PlayerService service = new PlayerService(players, memberships, mapper, statistics, combat);
        when(players.existsById(42L)).thenReturn(false);

        // Act
        ResourceNotFoundException error = assertThrows(ResourceNotFoundException.class, () -> service.getStatistics(42L));

        // Assert
        assertEquals("Player with id 42 not found.", error.getMessage());
        verify(statistics, never()).findById(42L);
        verify(combat, never()).findCombatTotals(42L);
    }
}
