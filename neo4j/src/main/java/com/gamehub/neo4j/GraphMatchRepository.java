package com.gamehub.neo4j;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class GraphMatchRepository {
    private final Driver driver;
    public GraphMatchRepository(Driver driver) { this.driver = driver; }
    private static final String QUERY = """
        MATCH (t:Tournament)-[:HAS_MATCH]->(m:Match)-[:TEAM_A]->(a:Team)
        MATCH (m)-[:TEAM_B]->(b:Team)
        RETURN m.id AS id, t.id AS tournamentId, a.id AS teamAId, a.name AS teamAName,
               b.id AS teamBId, b.name AS teamBName, m.format AS format, m.status AS status,
               m.winner_team_id AS winner, m.scheduled_at AS scheduledAt, m.created_at AS createdAt
        """;
    public List<MatchDetailsResponse> findAll() {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(QUERY + " ORDER BY id").list(GraphMatchRepository::map));
        }
    }
    public Optional<MatchDetailsResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(QUERY.replace("RETURN m.id", "WITH t, m, a, b WHERE m.id = $id RETURN m.id"), Map.of("id", id))
                .list(GraphMatchRepository::map).stream().findFirst());
        }
    }
    private static MatchDetailsResponse map(Record r) {
        return new MatchDetailsResponse(r.get("id").asLong(), r.get("tournamentId").asLong(),
            r.get("teamAId").asLong(), r.get("teamAName").asString(), r.get("teamBId").asLong(),
            r.get("teamBName").asString(), MatchFormat.valueOf(r.get("format").asString()),
            MatchStatus.valueOf(r.get("status").asString()), r.get("winner").isNull() ? null : r.get("winner").asLong(),
            GraphDates.read(r.get("scheduledAt")), GraphDates.read(r.get("createdAt")));
    }
}
