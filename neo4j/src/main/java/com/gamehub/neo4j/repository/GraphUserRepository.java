package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.springframework.stereotype.Repository;
import com.gamehub.dto.RegistrationResponse;
import com.gamehub.enums.UserRole;
import com.gamehub.exception.ResourceConflictException;

@Repository
public class GraphUserRepository {
    private final Driver driver;
    private final GraphCrudSupport crud;
    public GraphUserRepository(Driver driver, GraphCrudSupport crud) { this.driver = driver; this.crud = crud; }

    public RegistrationResponse create(String email, String passwordHash) {
        return crud.write(tx -> {
            if (tx.run("MATCH (u:AppUser) WHERE toLower(u.email) = $email RETURN count(u) AS total", Map.of("email", email)).single().get("total").asLong() > 0) {
                throw new ResourceConflictException("Email is already registered");
            }
            long id = tx.run("""
                MATCH (lock:GameHubCrudLock {id:'players-and-teams'})
                OPTIONAL MATCH (u:AppUser)
                WITH lock, coalesce(max(u.id), 0) AS highest
                SET lock.user_sequence = CASE WHEN coalesce(lock.user_sequence, 0) > highest
                    THEN lock.user_sequence + 1 ELSE highest + 1 END
                RETURN lock.user_sequence AS id
                """).single().get("id").asLong();
            tx.run("""
                CREATE (:AppUser {id:$id, email:$email, password_hash:$hash,
                                  role:'USER', is_enabled:true, created_at:datetime()})
                """, Map.of("id", id, "email", email, "hash", passwordHash)).consume();
            return new RegistrationResponse(id, email, UserRole.USER);
        });
    }

    public Optional<Account> findByEmail(String email) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> {
                var accounts = tx.run("""
                    MATCH (u:AppUser {email:$email})
                    RETURN u.email AS email, u.password_hash AS passwordHash,
                           u.role AS role, u.is_enabled AS enabled
                    LIMIT 2
                    """, Map.of("email", email)).list(row -> {
                        Object enabled = row.get("enabled").asObject();
                        boolean active = Boolean.TRUE.equals(enabled)
                                || (enabled instanceof Number number && number.longValue() == 1);
                        return new Account(row.get("email").asString(), row.get("passwordHash").asString(),
                                row.get("role").asString(), active);
                    });
                // Ambiguous accounts must never authenticate.
                return accounts.size() == 1 ? Optional.of(accounts.get(0)) : Optional.empty();
            });
        }
    }

    public record Account(String email, String passwordHash, String role, boolean enabled) {}
}
