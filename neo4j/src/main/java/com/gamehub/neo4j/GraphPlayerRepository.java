package com.gamehub.neo4j;

import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerTeamHistory;
import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Value;
import org.springframework.stereotype.Repository;

@Repository
public class GraphPlayerRepository {
    private final Driver driver;

    public GraphPlayerRepository(Driver driver) {
        this.driver = driver;
    }

    public Optional<PlayerResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(
                    "MATCH (p:Player {id: $id}) RETURN p.id AS id, p.nickname AS nickname",
                    Map.of("id", id)).list(row -> new PlayerResponse(row.get("id").asLong(),
                    row.get("nickname").asString())).stream().findFirst());
        }
    }

    public Optional<PlayerResponse> findByNickname(String nickname) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(
                    "MATCH (p:Player) WHERE toLower(p.nickname) = toLower($nickname) RETURN p.id AS id, p.nickname AS nickname",
                    Map.of("nickname", nickname)).list(row -> new PlayerResponse(row.get("id").asLong(),
                    row.get("nickname").asString())).stream().findFirst());
        }
    }

    public Optional<PlayerTeamHistory> findTeamHistory(long playerId) {
        String query = """
                MATCH (p:Player {id: $playerId})
                OPTIONAL MATCH (p)-[m:MEMBER_OF]->(t:Team)
                WITH p, m, t ORDER BY m.joined_at, t.id
                RETURN p.nickname AS nickname,
                       collect(t { .id, .name, joinedAt: m.joined_at, leftAt: m.left_at }) AS memberships
                """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("playerId", playerId))
                    .list(row -> new PlayerTeamHistory(playerId, row.get("nickname").asString(),
                            row.get("memberships").asList(GraphPlayerRepository::membership)))
                    .stream().findFirst());
        }
    }

    private static PlayerTeamHistory.Membership membership(Value value) {
        var leftAt = value.get("leftAt");
        return new PlayerTeamHistory.Membership(value.get("id").asLong(), value.get("name").asString(),
                value.get("joinedAt").asLocalDateTime(), leftAt.isNull() ? null : leftAt.asLocalDateTime());
    }
}
