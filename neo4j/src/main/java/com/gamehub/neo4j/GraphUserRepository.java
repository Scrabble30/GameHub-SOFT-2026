package com.gamehub.neo4j;

import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.springframework.stereotype.Repository;

@Repository
public class GraphUserRepository {
    private final Driver driver;
    public GraphUserRepository(Driver driver) { this.driver = driver; }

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
