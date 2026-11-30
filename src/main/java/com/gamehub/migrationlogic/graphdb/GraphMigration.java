package com.gamehub.migrationlogic.graphdb;

import com.gamehub.migrationlogic.MySqlSnapshot;
import com.gamehub.migrationlogic.graphdb.graphmappers.GraphPropertyMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Coordinates the migration from the MySQL snapshot to Neo4j.
 * Converts the data and asks the repository to create constraints.
 * Then saves and verifies the nodes and relationships.
 */
@Component
@Profile("migrate-neo4j")
@RequiredArgsConstructor
public class GraphMigration {
    private static final Logger logger = LoggerFactory.getLogger(GraphMigration.class);
    private final GraphPropertyMapper graphPropertyMapper;
    private final GraphMigrationRepository graphRepository;

    public void migrate(MySqlSnapshot snapshot) {
        logger.info("Starting Neo4j migration");
        var graphData = graphPropertyMapper.mapAll(snapshot);
        graphRepository.createConstraints();
        graphRepository.saveAndVerify(graphData);
        graphData.forEach((table, rows) -> logger.info("{}: {} verified rows", table, rows.size()));
        logger.info("Neo4j migration completed and verified");
    }
}
