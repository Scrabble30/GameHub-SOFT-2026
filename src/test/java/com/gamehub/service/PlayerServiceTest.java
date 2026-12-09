
package com.gamehub.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerStatisticsResponse;
import com.gamehub.entity.Player;
import com.gamehub.entity.PlayerStatistics;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.PlayerMapper;
import com.gamehub.repository.PlayerGameStatsRepository;
import com.gamehub.repository.PlayerRepository;
import com.gamehub.repository.PlayerStatisticsRepository;
import com.gamehub.repository.TeamPlayerRepository;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    private static final Long PLAYER_ID = 1L;
    private static final String PLAYER_NICKNAME = "TestPlayer";

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private TeamPlayerRepository teamPlayerRepository;

    @Mock
    private PlayerStatisticsRepository playerStatisticsRepository;

    @Mock
    private PlayerGameStatsRepository playerGameStatsRepository;

    @Mock
    private PlayerStatistics statistics;

    @Mock
    private PlayerGameStatsRepository.CombatTotals combatTotals;

    private PlayerService playerService;

    @BeforeEach
    void setUp() {
        playerService = new PlayerService(
                playerRepository,
                teamPlayerRepository,
                new PlayerMapper(),
                playerStatisticsRepository,
                playerGameStatsRepository);
    }

    @Test
    @DisplayName("TC-PS-01: Existing player returns player information")
    void getByNicknameReturnsExistingPlayer() {

        // Arrange
        Player player = Player.builder()
                .id(PLAYER_ID)
                .nickname(PLAYER_NICKNAME)
                .build();

        when(playerRepository.findByNicknameIgnoreCase(PLAYER_NICKNAME))
                .thenReturn(Optional.of(player));

        // Act
        PlayerResponse result = playerService.getByNickname(PLAYER_NICKNAME);

        // Assert
        assertAll(
                () -> assertEquals(PLAYER_ID, result.id()),
                () -> assertEquals(PLAYER_NICKNAME, result.nickname()));

        verify(playerRepository).findByNicknameIgnoreCase(PLAYER_NICKNAME);
    }

    @Test
    @DisplayName("TC-PS-03: Existing player without statistics throws exception")
    void getStatisticsThrowsWhenStatisticsAreMissing() {

        // Arrange
        when(playerRepository.existsById(PLAYER_ID)).thenReturn(true);

        when(playerStatisticsRepository.findById(PLAYER_ID))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> playerService.getStatistics(PLAYER_ID));

        // Assert
        assertNotNull(exception.getMessage());

        verify(playerRepository).existsById(PLAYER_ID);
        verify(playerStatisticsRepository).findById(PLAYER_ID);
        verify(playerGameStatsRepository, never()).findCombatTotals(PLAYER_ID);
    }

    @Test
    @DisplayName("TC-PS-04: Unknown player throws not found exception")
    void getByNicknameThrowsWhenPlayerDoesNotExist() {

        // Arrange
        when(playerRepository.findByNicknameIgnoreCase("NoSuchPlayer"))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> playerService.getByNickname("NoSuchPlayer"));

        // Assert
        assertEquals("Player not found: NoSuchPlayer", exception.getMessage());

        verify(playerRepository).findByNicknameIgnoreCase("NoSuchPlayer");
    }

    @Test
    @DisplayName("TC-PS-07: Player statistics are correctly mapped into response")
    void getStatisticsReturnsCorrectStatistics() {

        // Arrange
        LocalDateTime updatedAt = LocalDateTime.of(2026, 12, 1, 12, 0);

        when(playerRepository.existsById(PLAYER_ID)).thenReturn(true);

        when(playerStatisticsRepository.findById(PLAYER_ID))
                .thenReturn(Optional.of(statistics));

        when(statistics.getPlayerId()).thenReturn(PLAYER_ID);
        when(statistics.getGamesPlayed()).thenReturn(20);
        when(statistics.getWins()).thenReturn(12);
        when(statistics.getLosses()).thenReturn(8);
        when(statistics.getWinRate()).thenReturn(new BigDecimal("60.00"));
        when(statistics.getUpdatedAt()).thenReturn(updatedAt);

        when(playerGameStatsRepository.findCombatTotals(PLAYER_ID))
                .thenReturn(combatTotals);

        when(combatTotals.getKills()).thenReturn(150L);
        when(combatTotals.getDeaths()).thenReturn(90L);
        when(combatTotals.getAssists()).thenReturn(210L);

        // Act
        PlayerStatisticsResponse result = playerService.getStatistics(PLAYER_ID);

        // Assert
        assertAll(
                () -> assertEquals(PLAYER_ID, result.playerId()),
                () -> assertEquals(20, result.gamesPlayed()),
                () -> assertEquals(12, result.wins()),
                () -> assertEquals(8, result.losses()),
                () -> assertEquals(new BigDecimal("60.00"), result.winRate()),
                () -> assertEquals(150L, result.kills()),
                () -> assertEquals(90L, result.deaths()),
                () -> assertEquals(210L, result.assists()),
                () -> assertEquals(updatedAt, result.updatedAt()));

        verify(playerRepository).existsById(PLAYER_ID);
        verify(playerStatisticsRepository).findById(PLAYER_ID);
        verify(playerGameStatsRepository).findCombatTotals(PLAYER_ID);
    }
}
