package com.gamehub.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.neo4j.driver.Driver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.neo4j.test.autoconfigure.DataNeo4jTest;
import org.springframework.context.annotation.Import;

import com.gamehub.testconfig.Neo4jTestConfiguration;

@DataNeo4jTest
@Import(Neo4jTestConfiguration.class)
class Neo4jConnectionTest {

    @Autowired
    private Driver driver;

    @Test
    void connectsToNeo4j() {
        try (var session = driver.session()) {
            long result = session.run("RETURN 1 AS value").single().get("value").asLong();
            assertEquals(1L, result);
        }
    }
}
