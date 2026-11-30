package com.gamehub.migrationlogic.documentdb;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/**
 * Shows or deletes documents in the configured MongoDB database.
 * The clear script starts this class with the clear-mongo profile.
 * Documents are deleted only when the confirmation argument is supplied.
 */
@Component
@Profile("clear-mongo & !migrate-mongo & !migrate-neo4j")
public class ClearMongoDatabase implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(ClearMongoDatabase.class);
    private final MongoTemplate mongo;
    private final ConnectionString connection;

    public ClearMongoDatabase(MongoTemplate mongo, @Value("${spring.mongodb.uri}") String uri) {
        this.mongo = mongo;
        this.connection = new ConnectionString(uri);
    }

    @Override
    public void run(String... args) {
        MongoDatabase database = mongo.getDb();
        boolean confirmed = java.util.Arrays.asList(args).contains("--confirm-clear");
        logger.info("MongoDB hosts: {}; database: {}", connection.getHosts(), database.getName());
        for (String name : mongo.getCollectionNames().stream().sorted().toList()) {
            var collection = database.getCollection(name);
            if (confirmed) {
                long deleted = collection.deleteMany(new Document()).getDeletedCount();
                logger.info("Deleted {} documents from {}", deleted, name);
            } else {
                logger.info("{}: {} documents", name, collection.countDocuments());
            }
        }
    }
}
