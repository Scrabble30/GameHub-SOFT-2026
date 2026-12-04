
package com.gamehub.repository.graph;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.neo4j.driver.Driver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.neo4j.test.autoconfigure.DataNeo4jTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.PatchRequest;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.testconfig.Neo4jTestConfiguration;

@DataNeo4jTest
@Import({
        Neo4jTestConfiguration.class,
        GraphPatchRepository.class,
        GraphCrudSupport.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class GraphPatchRepositoryIntegrationTests {

    @Autowired
    private GraphPatchRepository patchRepository;

    @Autowired
    private Driver driver;

    @BeforeEach
    void cleanDatabase() {
        // Start each test with an empty graph.
        try (var session = driver.session()) {
            session.run("MATCH (n) DETACH DELETE n").consume();
        }
    }

    @Test
    void shouldCreateRetrieveUpdateAndDeletePatch() {

        // Arrange
        LocalDate releaseDate = LocalDate.of(2025, 1, 15);

        PatchRequest request = new PatchRequest(
                "16.1",
                releaseDate
        );

        // 1. Create a patch.
        var created = patchRepository.create(request);

        assertEquals("16.1", created.version());
        assertEquals(releaseDate, created.releaseDate());

        // 2. Retrieve the created patch.
        var retrieved = patchRepository.findById(created.id());

        assertTrue(retrieved.isPresent());
        assertEquals(created, retrieved.get());

        // 3. Check that duplicate patch versions are rejected.
        assertThrows(ResourceConflictException.class, () ->
                patchRepository.create(
                        new PatchRequest("16.1", releaseDate)
                )
        );

        // 4. Update the patch.
        LocalDate updatedDate = LocalDate.of(2025, 1, 29);

        var updated = patchRepository.update(
                created.id(),
                new PatchRequest("16.2", updatedDate)
        );

        assertEquals(created.id(), updated.id());
        assertEquals("16.2", updated.version());
        assertEquals(updatedDate, updated.releaseDate());

        // 5. Create a Game node and connect it to the patch.
        long gameId = 900001L;

        try (var session = driver.session()) {
            session.run("""
                    MATCH (p:Patch {id: $patchId})
                    CREATE (g:Game {id: $gameId})-[:PLAYED_ON]->(p)
                    """,
                    Map.of(
                            "patchId", created.id(),
                            "gameId", gameId
                    )).consume();
        }

        // 6. Verify that a referenced patch cannot be deleted.
        assertThrows(ResourceConflictException.class, () ->
                patchRepository.delete(created.id())
        );

        assertTrue(patchRepository.findById(created.id()).isPresent());

        // 7. Remove the relationship and test Game node.
        try (var session = driver.session()) {
            session.run("""
                    MATCH (g:Game {id: $gameId})
                          -[r:PLAYED_ON]->
                          (p:Patch {id: $patchId})
                    DELETE r, g
                    """,
                    Map.of(
                            "patchId", created.id(),
                            "gameId", gameId
                    )).consume();
        }

        // 8. Verify that the patch can now be deleted.
        patchRepository.delete(created.id());

        assertFalse(patchRepository.findById(created.id()).isPresent());
    }
}
