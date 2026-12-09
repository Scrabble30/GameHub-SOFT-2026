
package com.gamehub.controller;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import com.gamehub.entity.Player;
import com.gamehub.repository.PlayerRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MySqlTestConfiguration.class)
class PlayerSearchAccessIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Player player;

    @BeforeEach
    void setUp() {
        player = playerRepository.saveAndFlush(
                TestEntities.player("VisitorTest-" + UUID.randomUUID()));
    }

    @AfterEach
    void tearDown() {
        playerRepository.deleteById(player.getId());
    }

    @Test
    @WithAnonymousUser
    @DisplayName("TC-PS-09: Anonymous visitor can search for players")
    void anonymousVisitorCanSearchForPlayer() throws Exception {

        // Arrange
        String nickname = player.getNickname();

        // Act
        MvcResult result = mockMvc.perform(
                get("/api/mysql/players/lookup")
                        .param("nickname", nickname))
                .andReturn();

        // Assert
        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString());

        assertAll(
                () -> assertEquals(200, result.getResponse().getStatus()),
                () -> assertEquals(nickname, response.get("nickname").asText()),
                () -> assertEquals(player.getId().longValue(),
                        response.get("id").asLong())
        );
    }
}
