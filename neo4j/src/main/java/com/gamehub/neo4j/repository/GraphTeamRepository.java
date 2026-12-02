package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.TeamDto;
import com.gamehub.dto.TeamFilter;
import com.gamehub.dto.TeamRequestDto;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import java.util.HashMap;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
    private final GraphCrudSupport crud;

    public GraphTeamRepository(Driver driver, GraphCrudSupport crud) {
        this.driver = driver;
        this.crud = crud;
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

    public Page<TeamDto> findAll(TeamFilter filter, Pageable pageable) {
        var params = new HashMap<String, Object>();
        params.put("name", filter.name() == null || filter.name().isBlank() ? null : filter.name());
        params.put("shortName", filter.shortName() == null || filter.shortName().isBlank() ? null : filter.shortName());
        params.put("skip", pageable.getOffset()); params.put("limit", pageable.getPageSize());
        String order = GraphSort.orderBy(pageable.getSort(), Map.of("id", "id", "name", "name", "shortName", "shortName", "createdAt", "createdAt"));
        String where = " WHERE ($name IS NULL OR toLower(t.name) CONTAINS toLower($name)) AND ($shortName IS NULL OR toLower(t.short_name) CONTAINS toLower($shortName)) ";
        try (var session = driver.session()) {
            return session.executeRead(tx -> {
                long count = tx.run("MATCH (t:Team) " + where + " RETURN count(t) AS total", params).single().get("total").asLong();
                var items = tx.run("MATCH (t:Team) " + where +
                    " RETURN t.id AS id, t.name AS name, t.short_name AS shortName, t.created_at AS createdAt ORDER BY " + order + " SKIP $skip LIMIT $limit", params)
                    .list(r -> new TeamDto(r.get("id").asLong(), r.get("name").asString(), r.get("shortName").asString(null), dateTime(r.get("createdAt"))));
                return new PageImpl<>(items, pageable, count);
            });
        }
    }

    public TeamDto create(TeamRequestDto request) {
        return crud.write(tx -> {
            String name = request.name().trim();
            var params = new HashMap<String, Object>();
            params.put("name", name); params.put("shortName", request.shortName());
            if (tx.run("MATCH (t:Team) WHERE toLower(t.name) = toLower($name) RETURN count(t) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("A team with this name already exists.");
            long id = tx.run("""
                MATCH (lock:GameHubCrudLock {id:'players-and-teams'})
                OPTIONAL MATCH (t:Team)
                WITH lock, coalesce(max(t.id), 0) AS highest
                SET lock.team_sequence = CASE WHEN coalesce(lock.team_sequence, 0) > highest
                    THEN lock.team_sequence + 1 ELSE highest + 1 END
                RETURN lock.team_sequence AS id
                """).single().get("id").asLong();
            params.put("id", id);
            var row = tx.run("CREATE (t:Team {id:$id, name:$name, short_name:$shortName, created_at:datetime()}) RETURN t.created_at AS createdAt", params).single();
            return new TeamDto(id, name, request.shortName(), dateTime(row.get("createdAt")));
        });
    }

    public TeamDto update(long id, TeamRequestDto request) {
        return crud.write(tx -> {
            String name = request.name().trim();
            var params = new HashMap<String, Object>();
            params.put("id", id); params.put("name", name); params.put("shortName", request.shortName());
            if (!tx.run("MATCH (t:Team {id:$id}) RETURN t.id", params).hasNext())
                throw new ResourceNotFoundException("Team with id " + id + " not found.");
            if (tx.run("MATCH (t:Team) WHERE t.id <> $id AND toLower(t.name) = toLower($name) RETURN count(t) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("A team with this name already exists.");
            var row = tx.run("MATCH (t:Team {id:$id}) SET t.name=$name, t.short_name=$shortName RETURN t.created_at AS createdAt", params).single();
            return new TeamDto(id, name, request.shortName(), dateTime(row.get("createdAt")));
        });
    }

    public void delete(long id) {
        crud.write(tx -> {
            Map<String, Object> params = Map.of("id", id);
            if (!tx.run("MATCH (t:Team {id:$id}) RETURN t.id", params).hasNext())
                throw new ResourceNotFoundException("Team with id " + id + " not found.");
            if (tx.run("MATCH (t:Team {id:$id})-[r]-() RETURN count(r) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("The team cannot be deleted because it is in use.");
            tx.run("MATCH (t:Team {id:$id}) DELETE t", params).consume();
            return null;
        });
    }

    public TeamPlayerHistory.Membership addPlayer(long teamId, long playerId) {
        return crud.write(tx -> {
            var params = new HashMap<String, Object>(); params.put("teamId", teamId); params.put("playerId", playerId);
            if (!tx.run("MATCH (t:Team {id:$teamId}) RETURN t.id", params).hasNext())
                throw new ResourceNotFoundException("Team with id " + teamId + " not found.");
            var player = tx.run("MATCH (p:Player {id:$playerId}) RETURN p.nickname AS nickname", params);
            if (!player.hasNext()) throw new ResourceNotFoundException("Player with id " + playerId + " not found.");
            String nickname = player.single().get("nickname").asString();
            if (tx.run("MATCH (:Player {id:$playerId})-[m:MEMBER_OF]->(:Team {id:$teamId}) WHERE m.left_at IS NULL RETURN count(m) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("Player is already an active member of this team.");
            LocalDateTime joined = LocalDateTime.now().withNano(0);
            params.put("joinedAt", joined);
            while (tx.run("MATCH (:Player {id:$playerId})-[m:MEMBER_OF {joined_at:$joinedAt}]->(:Team {id:$teamId}) RETURN count(m) AS n", params).single().get("n").asLong() > 0) {
                joined = joined.plusSeconds(1); params.put("joinedAt", joined);
            }
            tx.run("MATCH (p:Player {id:$playerId}), (t:Team {id:$teamId}) CREATE (p)-[:MEMBER_OF {player_id:$playerId, team_id:$teamId, joined_at:$joinedAt}]->(t)", params).consume();
            return new TeamPlayerHistory.Membership(playerId, nickname, joined, null);
        });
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
