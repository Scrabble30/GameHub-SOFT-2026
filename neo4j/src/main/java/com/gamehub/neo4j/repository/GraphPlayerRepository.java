package com.gamehub.neo4j.repository;

import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerStatisticsResponse;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class GraphPlayerRepository {
    private final Driver driver;
    private final GraphCrudSupport crud;

    public GraphPlayerRepository(Driver driver, GraphCrudSupport crud) {
        this.driver = driver;
        this.crud = crud;
    }

    public Optional<PlayerResponse> findById(long id) {
        String query = """
                MATCH (p:Player {id: $id})
                RETURN p.id AS id, p.nickname AS nickname
                """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("id", id))
                    .list(GraphPlayerRepository::toPlayerResponse).stream().findFirst());
        }
    }

    public Optional<PlayerResponse> findByNickname(String nickname) {
        String query = """
                MATCH (p:Player)
                WHERE toLower(p.nickname) = toLower($nickname)
                RETURN p.id AS id, p.nickname AS nickname
                """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("nickname", nickname))
                    .list(GraphPlayerRepository::toPlayerResponse).stream().findFirst());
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

    public Page<PlayerResponse> findAll(PlayerFilter filter, Pageable pageable) {
        var params = new HashMap<String, Object>();
        params.put("nickname", filter.nickname() == null || filter.nickname().isBlank() ? null : filter.nickname());
        params.put("skip", pageable.getOffset());
        params.put("limit", pageable.getPageSize());
        String order = GraphSort.orderBy(pageable.getSort(), Map.of("id", "id", "nickname", "nickname", "createdAt", "createdAt"));
        String where = " WHERE $nickname IS NULL OR toLower(p.nickname) CONTAINS toLower($nickname) ";
        try (var session = driver.session()) {
            return session.executeRead(tx -> {
                long count = tx.run("MATCH (p:Player) " + where + " RETURN count(p) AS total", params).single().get("total").asLong();
                var rows = tx.run("MATCH (p:Player) " + where +
                    " RETURN p.id AS id, p.nickname AS nickname, p.created_at AS createdAt ORDER BY " + order + " SKIP $skip LIMIT $limit", params)
                    .list(GraphPlayerRepository::toPlayerResponse);
                return new PageImpl<>(rows, pageable, count);
            });
        }
    }

    public Optional<PlayerStatisticsResponse> findStatistics(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run("""
                MATCH (p:Player {id:$id})-[:HAS_STATISTICS]->(s:PlayerStatistics)
                OPTIONAL MATCH (p)-[:HAS_GAME_STATS]->(gs:PlayerGameStats)-[:FOR_GAME]->(g:Game)<-[:HAS_GAME]-(m:Match {status:'COMPLETED'})
                RETURN s.games_played AS games, s.wins AS wins, s.losses AS losses,
                       s.win_rate_hundredths AS rate, s.updated_at AS updatedAt,
                       coalesce(sum(gs.kills),0) AS kills, coalesce(sum(gs.deaths),0) AS deaths,
                       coalesce(sum(gs.assists),0) AS assists
                """, Map.of("id", id)).list(r -> new PlayerStatisticsResponse(id,
                    r.get("games").asInt(), r.get("wins").asInt(), r.get("losses").asInt(),
                    BigDecimal.valueOf(r.get("rate").asLong(), 2), r.get("kills").asLong(),
                    r.get("deaths").asLong(), r.get("assists").asLong(), GraphDates.read(r.get("updatedAt"))))
                .stream().findFirst());
        }
    }

    public PlayerResponse create(String nickname) {
        return crud.write(tx -> {
            Map<String, Object> params = Map.of("nickname", nickname);
            if (tx.run("MATCH (p:Player) WHERE toLower(p.nickname) = toLower($nickname) RETURN count(p) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("Player with nickname '" + nickname + "' already exists.");
            long id = tx.run("""
                MATCH (lock:GameHubCrudLock {id:'players-and-teams'})
                OPTIONAL MATCH (p:Player)
                WITH lock, coalesce(max(p.id), 0) AS highest
                SET lock.player_sequence = CASE WHEN coalesce(lock.player_sequence, 0) > highest
                    THEN lock.player_sequence + 1 ELSE highest + 1 END
                RETURN lock.player_sequence AS id
                """).single().get("id").asLong();
            tx.run("CREATE (:Player {id:$id, nickname:$nickname, created_at:datetime()})", Map.of("id", id, "nickname", nickname)).consume();
            return new PlayerResponse(id, nickname);
        });
    }

    public PlayerResponse update(long id, String nickname) {
        return crud.write(tx -> {
            Map<String, Object> params = Map.of("id", id, "nickname", nickname);
            if (!tx.run("MATCH (p:Player {id:$id}) RETURN p.id", params).hasNext())
                throw new ResourceNotFoundException("Player with id " + id + " not found.");
            if (tx.run("MATCH (p:Player) WHERE p.id <> $id AND toLower(p.nickname) = toLower($nickname) RETURN count(p) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("Player with nickname '" + nickname + "' already exists.");
            tx.run("MATCH (p:Player {id:$id}) SET p.nickname = $nickname", params).consume();
            return new PlayerResponse(id, nickname);
        });
    }

    public void delete(long id) {
        crud.write(tx -> {
            Map<String, Object> params = Map.of("id", id);
            if (!tx.run("MATCH (p:Player {id:$id}) RETURN p.id", params).hasNext())
                throw new ResourceNotFoundException("Player with id " + id + " not found.");
            if (tx.run("MATCH (p:Player {id:$id})-[r]-() RETURN count(r) AS n", params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("The player cannot be deleted because it is in use.");
            tx.run("MATCH (p:Player {id:$id}) DELETE p", params).consume();
            return null;
        });
    }

    private static PlayerTeamHistory.Membership membership(Value value) {
        var leftAt = value.get("leftAt");
        return new PlayerTeamHistory.Membership(value.get("id").asLong(), value.get("name").asString(),
                value.get("joinedAt").asLocalDateTime(), leftAt.isNull() ? null : leftAt.asLocalDateTime());
    }

    private static PlayerResponse toPlayerResponse(Record row) {
        return new PlayerResponse(row.get("id").asLong(), row.get("nickname").asString());
    }
}
