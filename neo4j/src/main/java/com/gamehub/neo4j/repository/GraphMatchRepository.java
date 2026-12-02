package com.gamehub.neo4j.repository;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.dto.GameResultRequest;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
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
    private final GraphCrudSupport crud;
    public GraphMatchRepository(Driver driver, GraphCrudSupport crud) { this.driver = driver; this.crud = crud; }
    private static final String MATCH_TEAMS = """
        MATCH (t:Tournament)-[:HAS_MATCH]->(m:Match)-[:TEAM_A]->(a:Team)
        MATCH (m)-[:TEAM_B]->(b:Team)
        """;
    private static final String MATCH_DETAILS = """
        RETURN m.id AS id, t.id AS tournamentId, a.id AS teamAId, a.name AS teamAName,
               b.id AS teamBId, b.name AS teamBName, m.format AS format, m.status AS status,
               m.winner_team_id AS winner, m.scheduled_at AS scheduledAt, m.created_at AS createdAt
        """;
    public List<MatchDetailsResponse> findAll() {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(MATCH_TEAMS + MATCH_DETAILS + " ORDER BY id")
                    .list(GraphMatchRepository::map));
        }
    }
    public Optional<MatchDetailsResponse> findById(long id) {
        try (var session = driver.session()) {
            String query = MATCH_TEAMS + "WHERE m.id = $id\n" + MATCH_DETAILS;
            return session.executeRead(tx -> tx.run(query, Map.of("id", id))
                .list(GraphMatchRepository::map).stream().findFirst());
        }
    }
    public void recordGameResult(long matchId, GameResultRequest request) {
        crud.write(tx -> {
            Map<String, Object> params = new HashMap<>();
            params.put("matchId", matchId);
            // Read the match and validate the incoming result.
            var matchResult = tx.run("MATCH (m:Match {id:$matchId}) RETURN m.team_a_id AS a, m.team_b_id AS b, m.status AS status, m.format AS format", params);
            if (!matchResult.hasNext()) {
                throw new ResourceNotFoundException("Match does not exist.");
            }
            var match = matchResult.single();
            long teamA = match.get("a").asLong(), teamB = match.get("b").asLong();
            String oldStatus = match.get("status").asString();
            if (oldStatus.equals("CANCELLED")) {
                throw new BusinessValidationException("Cannot record results for a cancelled match.");
            }
            if (request.winnerTeamId() == null || (request.winnerTeamId() != teamA && request.winnerTeamId() != teamB))
                throw new BusinessValidationException("The winner must participate in the match.");
            int maxGames = switch (match.get("format").asString()) {
                case "BO1" -> 1; case "BO3" -> 3; case "BO5" -> 5;
                default -> throw new BusinessValidationException("Unknown match format.");
            };
            if (request.gameNumber() == null || request.gameNumber() < 1 || request.gameNumber() > maxGames)
                throw new BusinessValidationException("Game number is invalid for this match format.");
            if (request.startedAt() == null || request.endedAt() == null || request.endedAt().isBefore(request.startedAt()))
                throw new BusinessValidationException("Provide valid game start and end times.");
            params.put("gameNumber", request.gameNumber());
            // Include the new or corrected result when checking the series.
            var games = new ArrayList<>(tx.run("""
                MATCH (:Match {id:$matchId})-[:HAS_GAME]->(g:Game)
                RETURN g.id AS id, g.game_number AS number, g.winner_team_id AS winner ORDER BY number
                """, params).list());
            var existing = games.stream().filter(g -> g.get("number").asInt() == request.gameNumber()).toList();
            if (existing.size() > 1) {
                throw new BusinessValidationException("Duplicate game numbers exist for this match.");
            }
            var winners = new java.util.TreeMap<Integer, Long>();
            for (var game : games) {
                int number = game.get("number").asInt();
                if (winners.containsKey(number)) {
                    throw new BusinessValidationException("Duplicate game numbers exist for this match.");
                }
                winners.put(number, game.get("winner").isNull() ? null : game.get("winner").asLong());
            }
            winners.put(request.gameNumber(), request.winnerTeamId());
            int winsA = 0, winsB = 0, expected = 1, needed = (maxGames + 1) / 2;
            for (var entry : winners.entrySet()) {
                if (entry.getKey() != expected++ || entry.getValue() == null || winners.size() > maxGames)
                    throw new BusinessValidationException("Record completed games consecutively, starting at 1.");
                if (entry.getValue() == teamA) winsA++;
                else if (entry.getValue() == teamB) winsB++;
                else throw new BusinessValidationException("An existing game has an invalid winner.");
            }
            if (winsA > needed || winsB > needed || (winsA == needed && winsB == needed))
                throw new BusinessValidationException("These results exceed the series win limit.");
            Long matchWinner = null;
            if (winsA == needed) matchWinner = teamA;
            else if (winsB == needed) matchWinner = teamB;
            if (matchWinner != null && !matchWinner.equals(winners.lastEntry().getValue()))
                throw new BusinessValidationException("A game was recorded after the series was decided.");
            // Create a game or update the existing game in the same transaction.
            long gameId;
            if (existing.isEmpty()) {
                gameId = tx.run("""
                    MATCH (lock:GameHubCrudLock {id:'players-and-teams'}) OPTIONAL MATCH (g:Game)
                    WITH lock, coalesce(max(g.id),0) AS highest
                    SET lock.game_sequence = CASE WHEN coalesce(lock.game_sequence,0) > highest THEN lock.game_sequence+1 ELSE highest+1 END
                    RETURN lock.game_sequence AS id
                    """).single().get("id").asLong();
                params.put("gameId",gameId);
                tx.run("MATCH (m:Match {id:$matchId}) CREATE (m)-[:HAS_GAME]->(:Game {id:$gameId, match_id:$matchId, game_number:$gameNumber, created_at:datetime()})",params).consume();
            } else {
                gameId = existing.get(0).get("id").asLong();
                params.put("gameId",gameId);
            }
            params.put("winner", request.winnerTeamId());
            params.put("started", request.startedAt()); params.put("ended", request.endedAt());
            tx.run("MATCH (g:Game {id:$gameId}) SET g.winner_team_id=$winner, g.started_at=$started, g.ended_at=$ended",params).consume();
            tx.run("MATCH (g:Game {id:$gameId})-[r:WON_BY]->() DELETE r",params).consume();
            tx.run("MATCH (g:Game {id:$gameId}), (t:Team {id:$winner}) CREATE (g)-[:WON_BY]->(t)",params).consume();
            // Keep the match winner and its graph relationship in sync.
            String newStatus = matchWinner == null ? "IN_PROGRESS" : "COMPLETED";
            params.put("status",newStatus); params.put("matchWinner",matchWinner);
            tx.run("MATCH (m:Match {id:$matchId}) SET m.status=$status, m.winner_team_id=$matchWinner",params).consume();
            tx.run("MATCH (m:Match {id:$matchId})-[r:WON_BY]->() DELETE r",params).consume();
            if (matchWinner != null)
                tx.run("MATCH (m:Match {id:$matchId}), (t:Team {id:$matchWinner}) CREATE (m)-[:WON_BY]->(t)",params).consume();
            // Match the MySQL audit trigger when the status changes.
            if (!oldStatus.equals(newStatus)) {
                long historyId = tx.run("""
                    MATCH (lock:GameHubCrudLock {id:'players-and-teams'}) OPTIONAL MATCH (h:MatchStatusChange)
                    WITH lock, coalesce(max(h.id),0) AS highest
                    SET lock.history_sequence = CASE WHEN coalesce(lock.history_sequence,0) > highest THEN lock.history_sequence+1 ELSE highest+1 END
                    RETURN lock.history_sequence AS id
                    """).single().get("id").asLong();
                params.put("historyId",historyId); params.put("oldStatus",oldStatus);
                tx.run("""
                    MATCH (m:Match {id:$matchId})
                    CREATE (m)-[:HAS_STATUS_CHANGE]->(:MatchStatusChange {id:$historyId, match_id:$matchId,
                        old_status:$oldStatus, new_status:$status, changed_at:datetime()})
                    """,params).consume();
            }
            return null;
        });
    }
    private static MatchDetailsResponse map(Record r) {
        return new MatchDetailsResponse(r.get("id").asLong(), r.get("tournamentId").asLong(),
            r.get("teamAId").asLong(), r.get("teamAName").asString(), r.get("teamBId").asLong(),
            r.get("teamBName").asString(), MatchFormat.valueOf(r.get("format").asString()),
            MatchStatus.valueOf(r.get("status").asString()), r.get("winner").isNull() ? null : r.get("winner").asLong(),
            GraphDates.read(r.get("scheduledAt")), GraphDates.read(r.get("createdAt")));
    }
}
