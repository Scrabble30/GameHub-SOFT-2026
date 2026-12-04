
package com.gamehub.repository.graph;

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

import com.gamehub.dto.CoachRequest;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.testconfig.Neo4jTestConfiguration;

@DataNeo4jTest
@Import({
        Neo4jTestConfiguration.class,
        GraphCoachRepository.class,
        GraphCrudSupport.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class GraphCoachRepositoryIntegrationTests {

    @Autowired
    private GraphCoachRepository coachRepository;

    @Autowired
    private Driver driver;

    @BeforeEach
    void cleanDatabase() {
        try (var session = driver.session()) {
            session.run("MATCH (n) DETACH DELETE n").consume();
        }
    }

    @Test
    void shouldManageCoachesAndProtectTeamHistory() {

        // 1. Create a coach.
        var request = new CoachRequest(
                "Alex Johnson",
                "AJ",
                "Denmark"
        );

        var created = coachRepository.create(request);

        assertEquals("Alex Johnson", created.name());
        assertEquals("AJ", created.nickname());
        assertEquals("Denmark", created.nationality());

        // 2. Retrieve the coach.
        var retrieved = coachRepository.findById(created.id());

        assertTrue(retrieved.isPresent());
        assertEquals(created, retrieved.get());

        // 3. Update the coach.
        var updated = coachRepository.update(
                created.id(),
                new CoachRequest(
                        "Alex Johnson Updated",
                        "Alex",
                        "Sweden"
                )
        );

        assertEquals(created.id(), updated.id());
        assertEquals("Alex Johnson Updated", updated.name());
        assertEquals("Alex", updated.nickname());
        assertEquals("Sweden", updated.nationality());

        // 4. Create a Team node and connect it to the coach.
        long teamId = 900001L;

        try (var session = driver.session()) {
            session.run("""
                    MATCH (c:Coach {id: $coachId})
                    CREATE (t:Team {
                        id: $teamId,
                        name: 'Integration Test Team'
                    })
                    CREATE (c)-[:COACHED {
                        joined_at: date('2025-01-01')
                    }]->(t)
                    """,
                    Map.of(
                            "coachId", created.id(),
                            "teamId", teamId
                    )).consume();
        }

        // 5. Verify that updating the coach preserved the relationship.
        try (var session = driver.session()) {
            long relationships = session.run("""
                    MATCH (c:Coach {id: $coachId})
                          -[r:COACHED]->
                          (:Team {id: $teamId})
                    RETURN count(r) AS total
                    """,
                    Map.of(
                            "coachId", created.id(),
                            "teamId", teamId
                    ))
                    .single()
                    .get("total")
                    .asLong();

            assertEquals(1, relationships);
        }

        // 6. A coach with team history cannot be deleted.
        assertThrows(ResourceConflictException.class, () ->
                coachRepository.delete(created.id())
        );

        assertTrue(coachRepository.findById(created.id()).isPresent());

        // 7. Remove the relationship and test Team node.
        try (var session = driver.session()) {
            session.run("""
                    MATCH (c:Coach {id: $coachId})
                          -[r:COACHED]->
                          (t:Team {id: $teamId})
                    DELETE r, t
                    """,
                    Map.of(
                            "coachId", created.id(),
                            "teamId", teamId
                    )).consume();
        }

        // 8. The coach can now be deleted.
        coachRepository.delete(created.id());

        assertFalse(coachRepository.findById(created.id()).isPresent());
    }
}
