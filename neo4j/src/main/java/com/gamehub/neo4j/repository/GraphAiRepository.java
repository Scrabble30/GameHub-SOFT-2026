package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.springframework.stereotype.Repository;

@Repository
public class GraphAiRepository {
    private final Driver driver;
    public GraphAiRepository(Driver driver) { this.driver = driver; }

    public Optional<SavedAnalysis> find(long playerId, long teamId) {
        String query = """
            MATCH (a:PlayerAnalysis {player_id: $playerId, team_id: $teamId})
            RETURN a.question AS question, a.analysis AS analysis, a.generated_at AS generatedAt
            """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("playerId", playerId, "teamId", teamId))
                .list(row -> new SavedAnalysis(playerId, teamId, row.get("question").asString(),
                    row.get("analysis").asString(), GraphDates.read(row.get("generatedAt"))))
                .stream().findFirst());
        }
    }

    public record SavedAnalysis(Long playerId, Long teamId, String question, String analysis, LocalDateTime generatedAt) {}
}
