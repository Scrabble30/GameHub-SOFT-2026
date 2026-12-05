package com.gamehub.testconfig;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class MySqlTestConfiguration {

    private static final String INIT_DIRECTORY = "data/database/init";

    @Bean
    @ServiceConnection
    @SuppressWarnings("resource")
    public MySQLContainer mySQLContainer() {
        MySQLContainer container = new MySQLContainer("mysql:9.5.0")
                .withDatabaseName("gameHub")
                .withUsername("gamehub_app");

        for (Path script : schemaScripts()) {
            container = container.withCopyFileToContainer(
                    MountableFile.forHostPath(script.toAbsolutePath().toString()),
                    "/docker-entrypoint-initdb.d/" + script.getFileName());
        }

        return container;
    }

    /**
     * Loads the schema and views, but not
     * the *populate* scripts. Tests create their own data instead of sharing
     * the production seed.
     */
    private static List<Path> schemaScripts() {
        try (Stream<Path> files = Files.list(Path.of(INIT_DIRECTORY))) {
            return files
                    .filter(path -> path.getFileName().toString().endsWith(".sql"))
                    .filter(path -> !path.getFileName().toString().contains("populate"))
                    .sorted()
                    .toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Could not read MySQL init scripts from " + INIT_DIRECTORY, exception);
        }
    }
}
