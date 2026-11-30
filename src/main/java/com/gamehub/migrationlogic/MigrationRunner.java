package com.gamehub.migrationlogic;

import java.sql.Connection;
import javax.sql.DataSource;
import com.gamehub.migrationlogic.documentdb.MongoMigrationService;
import com.gamehub.migrationlogic.graphdb.GraphMigration;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Starts the selected database migrations when the application starts.
 * Reads one MySQL snapshot and passes it to each selected migration.
 * MongoDB runs before Neo4j when both profiles are enabled.
 */
@Component
@Profile("migrate-mongo | migrate-neo4j")
@RequiredArgsConstructor
public class MigrationRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(MigrationRunner.class);
    private final DataSource dataSource;
    private final Environment environment;
    private final ObjectProvider<MongoMigrationService> mongo;
    private final ObjectProvider<GraphMigration> graph;

    @Override
    public void run(String... args) throws Exception {
        boolean migrateMongo = environment.matchesProfiles("migrate-mongo");
        boolean migrateGraph = environment.matchesProfiles("migrate-neo4j");
        log.info("Migration starting: MongoDB={}, Neo4j={}", migrateMongo, migrateGraph);
        MySqlSnapshot snapshot;
        try (Connection connection = dataSource.getConnection()) {
            snapshot = MySqlSnapshot.read(connection);
        } catch (Exception e) {
            log.error("Could not read the MySQL migration snapshot", e);
            throw e;
        }
        snapshot.tables().forEach((table, rows) -> log.info("Read {} rows from {}", rows.size(), table));
        if (migrateMongo) {
            try {
                mongo.getObject().migrate(snapshot);
            } catch (Exception e) {
                log.error("MongoDB migration failed; previously saved documents may remain", e);
                throw e;
            }
        }
        if (migrateGraph) {
            try {
                graph.getObject().migrate(snapshot);
            } catch (Exception e) {
                log.error("Neo4j migration failed", e);
                throw e;
            }
        }
        log.info("Selected migrations completed");
    }
}
