package com.gamehub.jacoco.controller;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamehub.controller.PlayerController;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class PlayerControllerTest {

    @Mock
    private PlayerService playerService;

    @InjectMocks
    private PlayerController playerController;

    /* Check that spaces around a nickname are removed before the lookup
       and that the player returned by the service is returned. */
    @Test
    void trimsNicknameBeforeLookingUpPlayer() {
        // Arrange
        PlayerResponse player = new PlayerResponse(1L, "Frost");
        when(playerService.getByNickname("Frost")).thenReturn(player);

        // Act
        ResponseEntity<PlayerResponse> result = playerController.getByNickname("  Frost  ");

        // Assert
        verify(playerService).getByNickname("Frost");
        assertSame(player, result.getBody());
    }
}
