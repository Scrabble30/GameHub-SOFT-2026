package com.gamehub.service.document;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.entity.document.MongoSequenceDocument;
import com.gamehub.entity.document.PlayerDocument;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.repository.document.TeamDocumentRepository;
import com.gamehub.testconfig.MongoTestConfiguration;

@DataMongoTest
@Import({
        MongoTestConfiguration.class,
        MongoTeamService.class,
        MongoIdSequenceService.class
})
class MongoTeamServiceIntegrationTests {

    @Autowired
    private MongoTeamService teamService;

    @Autowired
    private TeamDocumentRepository teamRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    // Reset the database state before every test.
    @BeforeEach
    void cleanDatabase() {
    teamRepository.deleteAll();
    mongoTemplate.dropCollection(MongoSequenceDocument.class);
    mongoTemplate.dropCollection(PlayerDocument.class);
}

    @Test
    void shouldCreateAndRetrieveTeam() {

        // Arrange
        TeamRequestDto request = new TeamRequestDto(
                "Integration Test Team",
                "ITT"
        );

        // Act
        TeamDto created = teamService.create(request);

        TeamDto retrieved = teamService.getById(created.id());

        // Assert
        assertNotNull(created.id());
        assertEquals("Integration Test Team", retrieved.name());
        assertEquals("ITT", retrieved.shortName());
        assertNotNull(retrieved.createdAt());

        // Verify that the document actually exists in MongoDB.
        assertTrue(teamRepository.existsById(created.id()));
    }

    @Test
    void shouldUpdateExistingTeam() {

        // Arrange
        TeamDto created = teamService.create(
                new TeamRequestDto("Original Team", "ORG")
        );

        // Act
        TeamDto updated = teamService.update(
                created.id(),
                new TeamRequestDto("Updated Team", "UPD")
        );

        // Assert
        assertEquals(created.id(), updated.id());
        assertEquals("Updated Team", updated.name());
        assertEquals("UPD", updated.shortName());

        // Verify the updated document was persisted.
        TeamDto retrieved = teamService.getById(created.id());

        assertEquals("Updated Team", retrieved.name());
        assertEquals("UPD", retrieved.shortName());
    }

    @Test
    void shouldFilterTeamsByName() {

        // Arrange
        teamService.create(
                new TeamRequestDto("Integration Alpha", "IAL")
        );

        teamService.create(
                new TeamRequestDto("Integration Beta", "IBE")
        );

        teamService.create(
                new TeamRequestDto("External Team", "EXT")
        );

        TeamFilter filter = new TeamFilter("Integration", null);

        // Act
        Page<TeamDto> result = teamService.getAll(
                filter,
                PageRequest.of(0, 10)
        );

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());

        assertTrue(result.getContent().stream()
                .allMatch(team -> team.name().contains("Integration")));
    }

    @Test
    void shouldDeleteTeamWithoutReferences() {

        // Arrange
        TeamDto created = teamService.create(
                new TeamRequestDto("Team To Delete", "DEL")
        );

        assertTrue(teamRepository.existsById(created.id()));

        // Act
        teamService.deleteById(created.id());

        // Assert
        assertFalse(teamRepository.existsById(created.id()));
        assertEquals(0, teamRepository.count());
    }

    @Test
    void shouldRejectDuplicateTeamNames() {

        // Arrange
        teamService.create(
                new TeamRequestDto("Duplicate Team", "DUP")
        );

        TeamRequestDto duplicateRequest = new TeamRequestDto(
                "Duplicate Team",
                "DUP2"
        );

        // Act and Assert
        assertThrows(
                ResourceConflictException.class,
                () -> teamService.create(duplicateRequest)
        );

        // Verify that the rejected operation did not create another team.
        assertEquals(1, teamRepository.count());
    }


@Test
void shouldRejectDeletingTeamWithPlayerMembershipHistory() {

    // Arrange: create a team.
    TeamDto team = teamService.create(
            new TeamRequestDto("Team With Player", "TWP"));

    // Create a player whose embedded team history references that team.
    PlayerDocument player = new PlayerDocument();
    player.setId(999999L);
    player.setNickname("IntegrationTestPlayer");
    player.setCreatedAt(LocalDateTime.now());

    player.setTeamHistory(List.of(
            new PlayerDocument.TeamMembership(
                    team.id(),
                    LocalDateTime.now(),
                    null
            )
    ));

    mongoTemplate.save(player);

    // Act & Assert: deletion must be rejected.
    assertThrows(
            ResourceConflictException.class,
            () -> teamService.deleteById(team.id())
    );

    // Verify that the team still exists in MongoDB.
    assertTrue(teamRepository.existsById(team.id()));

    // Verify that the player's embedded history is still persisted.
    PlayerDocument savedPlayer = mongoTemplate.findById(
            player.getId(),
            PlayerDocument.class
    );

    assertNotNull(savedPlayer);
    assertEquals(
            team.id(),
            savedPlayer.getTeamHistory().get(0).getTeamId()
    );
}

}
