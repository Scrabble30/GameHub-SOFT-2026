package com.gamehub.neo4j;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamPlayerHistory;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Value;
import org.springframework.stereotype.Repository;

@Repository
public class GraphTeamRepository {
    private final Driver driver;

    public GraphTeamRepository(Driver driver) {
        this.driver = driver;
    }

    public Optional<TeamDto> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run("""
                    MATCH (t:Team {id: $id})
                    RETURN t.id AS id, t.name AS name, t.short_name AS shortName, t.created_at AS createdAt
                    """, Map.of("id", id)).list(row -> new TeamDto(row.get("id").asLong(),
                    row.get("name").asString(), row.get("shortName").asString(null),
                    dateTime(row.get("createdAt")))).stream().findFirst());
        }
    }

    public Optional<TeamPlayerHistory> findPlayerHistory(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run("""
                    MATCH (t:Team {id: $id})
                    OPTIONAL MATCH (p:Player)-[m:MEMBER_OF]->(t)
                    WITH t, p, m ORDER BY m.joined_at, p.id
                    RETURN t.name AS name,
                        collect(p { .id, .nickname, joinedAt: m.joined_at, leftAt: m.left_at }) AS players
                    """, Map.of("id", id)).list(row -> new TeamPlayerHistory(id, row.get("name").asString(),
                    row.get("players").asList(GraphTeamRepository::membership))).stream().findFirst());
        }
    }

    private static TeamPlayerHistory.Membership membership(Value value) {
        return new TeamPlayerHistory.Membership(value.get("id").asLong(), value.get("nickname").asString(),
                dateTime(value.get("joinedAt")), dateTime(value.get("leftAt")));
    }

    private static LocalDateTime dateTime(Value value) {
        if (value.isNull()) return null;
        Object date = value.asObject();
        if (date instanceof ZonedDateTime zoned) return zoned.withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        if (date instanceof OffsetDateTime offset) return offset.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        return value.asLocalDateTime();
    }
}
