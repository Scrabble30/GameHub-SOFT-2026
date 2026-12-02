package com.gamehub.neo4j;

import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.TournamentStandingResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class GraphTournamentRepository {
    private final Driver driver;
    public GraphTournamentRepository(Driver driver) { this.driver = driver; }
    private static final String PROJECTION = " RETURN t.id AS id, t.name AS name, t.start_date AS startDate, t.end_date AS endDate, t.created_at AS createdAt ";
    private static final String FILTER = """
        WHERE ($name IS NULL OR toLower(t.name) CONTAINS toLower($name))
          AND ($startGte IS NULL OR t.start_date >= $startGte)
          AND ($startLte IS NULL OR t.start_date <= $startLte)
          AND ($endGte IS NULL OR t.end_date >= $endGte)
          AND ($endLte IS NULL OR t.end_date <= $endLte)
        """;
    public Optional<TournamentResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run("MATCH (t:Tournament {id:$id})" + PROJECTION, Map.of("id",id))
                .list(GraphTournamentRepository::map).stream().findFirst());
        }
    }
    public Page<TournamentResponse> findAll(TournamentFilter filter, Pageable pageable) {
        Map<String,Object> params = new HashMap<>();
        params.put("name", filter.name() == null || filter.name().isBlank() ? null : filter.name());
        params.put("startGte", filter.startDateGte()); params.put("startLte", filter.startDateLte());
        params.put("endGte", filter.endDateGte()); params.put("endLte", filter.endDateLte());
        params.put("skip", pageable.getOffset()); params.put("limit", pageable.getPageSize());
        String sort = sortClause(pageable.getSort());
        try (var session = driver.session()) {
            return session.executeRead(tx -> {
                long count = tx.run("MATCH (t:Tournament) " + FILTER + " RETURN count(t) AS total",params).single().get("total").asLong();
                var items = tx.run("MATCH (t:Tournament) " + FILTER + PROJECTION + sort + " SKIP $skip LIMIT $limit",params)
                    .list(GraphTournamentRepository::map);
                return new PageImpl<>(items,pageable,count);
            });
        }
    }
    private static String sortClause(Sort sort) {
        StringBuilder result = new StringBuilder(" ORDER BY ");
        for (Sort.Order order : sort) {
            String field = switch (order.getProperty()) {
                case "id" -> "id"; case "name" -> "name"; case "startDate" -> "startDate";
                case "endDate" -> "endDate"; case "createdAt" -> "createdAt";
                default -> throw new IllegalArgumentException("Unsupported sort field: " + order.getProperty());
            };
            if (result.length() > " ORDER BY ".length()) result.append(", ");
            result.append(field).append(order.isAscending() ? " ASC" : " DESC");
        }
        if (result.length() == " ORDER BY ".length()) result.append("id ASC");
        return result.toString();
    }
    public List<TournamentStandingResponse> standings(long id) {
        String query = """
          MATCH (team:Team)-[:REGISTERED_FOR]->(t:Tournament {id:$id})
          OPTIONAL MATCH (t)-[:HAS_MATCH]->(m:Match)
          WHERE m.status = 'COMPLETED' AND (m.team_a_id = team.id OR m.team_b_id = team.id)
          WITH team, count(m) AS played, sum(CASE WHEN m.winner_team_id = team.id THEN 1 ELSE 0 END) AS wins
          RETURN team.id AS id, team.name AS name, played, wins
          ORDER BY wins DESC, CASE WHEN played = 0 THEN -1.0 ELSE toFloat(wins)/played END DESC, name, id
          """;
        try (var session = driver.session()) {
            return session.executeRead(tx -> tx.run(query, Map.of("id",id)).list(r -> {
                long played = r.get("played").asLong(), wins = r.get("wins").asLong();
                BigDecimal rate = played == 0 ? null : BigDecimal.valueOf(wins).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(played),2,RoundingMode.HALF_UP);
                return new TournamentStandingResponse(r.get("id").asLong(), r.get("name").asString(), played, wins, played-wins, rate);
            }));
        }
    }
    private static TournamentResponse map(Record r) {
        return new TournamentResponse(r.get("id").asLong(), r.get("name").asString(), GraphDates.read(r.get("startDate")),
            GraphDates.read(r.get("endDate")), GraphDates.read(r.get("createdAt")));
    }
}
