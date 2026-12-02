package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.PlayerGameItemResponse;
import com.gamehub.dto.PlayerGameStatsResponse;
import org.neo4j.driver.Driver;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class GraphGameRepository {
    private final Driver driver;
    public GraphGameRepository(Driver driver) { this.driver = driver; }

    public Optional<PlayerGameStatsResponse> findStats(long gameId, long playerId) {
        String query = """
            MATCH (p:Player {id:$playerId})-[:HAS_GAME_STATS]->(s:PlayerGameStats {game_id:$gameId, player_id:$playerId})-[:FOR_GAME]->(:Game {id:$gameId})
            MATCH (s)-[:REPRESENTED]->(t:Team), (s)-[:PLAYED_CHAMPION]->(c:Champion)
            RETURN p.nickname AS nickname, t.id AS teamId, t.name AS teamName,
                   c.id AS championId, c.name AS championName, s.kills AS kills, s.deaths AS deaths, s.assists AS assists
            """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("gameId",gameId,"playerId",playerId))
                .list(r -> new PlayerGameStatsResponse(gameId, playerId, r.get("nickname").asString(),
                    r.get("teamId").asLong(), r.get("teamName").asString(), r.get("championId").asLong(),
                    r.get("championName").asString(), r.get("kills").asInt(), r.get("deaths").asInt(), r.get("assists").asInt()))
                .stream().findFirst());
        }
    }

    public List<PlayerGameItemResponse> findItems(long gameId, long playerId) {
        String query = """
            MATCH (:PlayerGameStats {game_id:$gameId, player_id:$playerId})-[r:USED_ITEM]->(i:Item)
            RETURN r.item_slot AS slot, i.id AS id, i.external_item_id AS externalId, i.name AS name,
                   i.description AS description, i.gold_cost AS cost ORDER BY slot
            """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("gameId",gameId,"playerId",playerId))
                .list(r -> new PlayerGameItemResponse(gameId, playerId, r.get("slot").asInt(), r.get("id").asLong(),
                    r.get("externalId").isNull() ? null : r.get("externalId").asLong(), r.get("name").asString(),
                    r.get("description").asString(null), r.get("cost").asLong())));
        }
    }
}
