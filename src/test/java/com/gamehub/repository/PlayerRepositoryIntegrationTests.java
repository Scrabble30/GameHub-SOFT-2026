package com.gamehub.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import com.gamehub.entity.Player;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MySqlTestConfiguration.class)
class PlayerRepositoryIntegrationTests {

    @Autowired
    private PlayerRepository playerRepository;

    private Player player;

    @BeforeEach
    void setUp() {
        player = playerRepository.saveAndFlush(
                TestEntities.player("test-player"));
    }

    @Test
    void findByIdReturnsSavedPlayer() {
        assertEquals("test-player",
                playerRepository.findById(player.getId()).orElseThrow().getNickname());
    }

    @Test
    @DisplayName("TC-PS-02: Partial nickname does not match full nickname")
    void findByNicknameIgnoreCaseFindsPlayer() {
        assertTrue(playerRepository
                .findByNicknameIgnoreCase("TEST-PLAYER")
                .isPresent());
    }


@Test
@DisplayName("TC-PS-05: Partial nickname does not match full nickname")
void findByNicknameIgnoreCaseDoesNotFindPartialNickname() {

    // Arrange
    String partialNickname = "test";

    // Act
    var result = playerRepository.findByNicknameIgnoreCase(partialNickname);

    // Assert
    assertTrue(result.isEmpty());
}


    
}
