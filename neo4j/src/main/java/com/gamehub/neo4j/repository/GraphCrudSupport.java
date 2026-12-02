package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import java.util.function.Function;
import org.neo4j.driver.Driver;
import org.neo4j.driver.TransactionContext;
import org.springframework.stereotype.Component;

/** Serializes player/team changes so IDs, names and memberships are checked atomically. */
@Component
public class GraphCrudSupport {
    private final Driver driver;
    private volatile boolean constraintReady;

    public GraphCrudSupport(Driver driver) { this.driver = driver; }

    public <T> T write(Function<TransactionContext, T> action) {
        ensureConstraint();
        try (var session = driver.session()) {
            return session.executeWrite(tx -> {
                tx.run("""
                    MERGE (lock:GameHubCrudLock {id:'players-and-teams'})
                    SET lock.version = coalesce(lock.version, 0) + 1
                    """).consume();
                return action.apply(tx);
            });
        }
    }

    private synchronized void ensureConstraint() {
        if (constraintReady) return;
        try (var session = driver.session()) {
            session.run("""
                CREATE CONSTRAINT gamehub_crud_lock IF NOT EXISTS
                FOR (lock:GameHubCrudLock) REQUIRE lock.id IS UNIQUE
                """).consume();
        }
        constraintReady = true;
    }
}
