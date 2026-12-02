package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.dto.TournamentFilter;
import com.gamehub.dto.TournamentRequest;
import com.gamehub.dto.TournamentTeamResponse;
import com.gamehub.dto.MatchRequest;
import com.gamehub.dto.MatchResponse;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.exception.ResourceConflictException;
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
    private final GraphCrudSupport crud;
    public GraphTournamentRepository(Driver driver, GraphCrudSupport crud) { this.driver = driver; this.crud = crud; }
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
                default -> throw new BusinessValidationException("Unsupported sort field: " + order.getProperty());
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
          ORDER BY wins DESC, CASE WHEN played = 0 THEN -1.0 ELSE round(10000.0 * wins / played) / 100.0 END DESC, name, id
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
    public TournamentResponse create(TournamentRequest request) {
        return crud.write(tx -> {
            long id = tx.run("""
                MATCH (lock:GameHubCrudLock {id:'players-and-teams'})
                OPTIONAL MATCH (t:Tournament)
                WITH lock, coalesce(max(t.id), 0) AS highest
                SET lock.tournament_sequence = CASE WHEN coalesce(lock.tournament_sequence,0) > highest
                    THEN lock.tournament_sequence + 1 ELSE highest + 1 END
                RETURN lock.tournament_sequence AS id
                """).single().get("id").asLong();
            Map<String,Object> params = new HashMap<>();
            params.put("id",id); params.put("name",request.name().trim());
            params.put("start",request.startDate()); params.put("end",request.endDate());
            return map(tx.run("""
                CREATE (t:Tournament {id:$id, name:$name, start_date:$start, end_date:$end, created_at:datetime()})
                """ + PROJECTION, params).single());
        });
    }
    public TournamentResponse update(long id, TournamentRequest request) {
        return crud.write(tx -> {
            Map<String,Object> params = new HashMap<>();
            params.put("id",id); params.put("name",request.name().trim());
            params.put("start",request.startDate()); params.put("end",request.endDate());
            var result = tx.run("MATCH (t:Tournament {id:$id}) SET t.name=$name, t.start_date=$start, t.end_date=$end" + PROJECTION, params);
            if (!result.hasNext()) throw new ResourceNotFoundException("Tournament with id " + id + " not found.");
            return map(result.single());
        });
    }
    public void delete(long id) {
        crud.write(tx -> {
            Map<String,Object> params = Map.of("id",id);
            if (!tx.run("MATCH (t:Tournament {id:$id}) RETURN t.id",params).hasNext())
                throw new ResourceNotFoundException("Tournament with id " + id + " not found.");
            if (tx.run("MATCH (t:Tournament {id:$id})-[r]-() WHERE type(r) <> 'HELD_AT' RETURN count(r) AS n",params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("The tournament cannot be deleted because it has registered teams or matches.");
            tx.run("MATCH (t:Tournament {id:$id}) DETACH DELETE t",params).consume();
            return null;
        });
    }
    public TournamentTeamResponse registerTeam(long tournamentId, long teamId) {
        return crud.write(tx -> {
            Map<String,Object> params = Map.of("tournamentId",tournamentId,"teamId",teamId);
            var t = tx.run("MATCH (t:Tournament {id:$tournamentId}) RETURN t.name AS name",params);
            if (!t.hasNext()) throw new ResourceNotFoundException("Tournament with id " + tournamentId + " not found.");
            String tournamentName = t.single().get("name").asString();
            var team = tx.run("MATCH (t:Team {id:$teamId}) RETURN t.name AS name",params);
            if (!team.hasNext()) throw new ResourceNotFoundException("Team with id " + teamId + " not found.");
            String teamName = team.single().get("name").asString();
            if (tx.run("MATCH (:Team {id:$teamId})-[r:REGISTERED_FOR]->(:Tournament {id:$tournamentId}) RETURN count(r) AS n",params).single().get("n").asLong() > 0)
                throw new ResourceConflictException("Team is already registered");
            var joined = java.time.LocalDateTime.now().withNano(0);
            Map<String,Object> values = new HashMap<>(params); values.put("joined",joined);
            tx.run("MATCH (team:Team {id:$teamId}), (t:Tournament {id:$tournamentId}) CREATE (team)-[:REGISTERED_FOR {team_id:$teamId, tournament_id:$tournamentId, registered_at:$joined}]->(t)",values).consume();
            return new TournamentTeamResponse(tournamentId,tournamentName,teamId,teamName,joined);
        });
    }
    public MatchResponse scheduleMatch(long tournamentId, MatchRequest request) {
        return crud.write(tx -> {
            Map<String,Object> params = new HashMap<>();
            params.put("tournamentId",tournamentId); params.put("a",request.teamAId()); params.put("b",request.teamBId());
            if (!tx.run("MATCH (t:Tournament {id:$tournamentId}) RETURN t.id",params).hasNext())
                throw new ResourceNotFoundException("Tournament with id " + tournamentId + " not found.");
            if (request.teamAId() == null || request.teamBId() == null || request.format() == null)
                throw new BusinessValidationException("Both teams and the match format are required.");
            if (request.teamAId().equals(request.teamBId())) throw new BusinessValidationException("A team cannot play against itself");
            var teams = tx.run("MATCH (a:Team {id:$a}), (b:Team {id:$b}) RETURN a.name AS aName, b.name AS bName",params);
            if (!teams.hasNext()) throw new ResourceNotFoundException("A selected team was not found.");
            var names = teams.single(); String aName = names.get("aName").asString(), bName = names.get("bName").asString();
            long registered = tx.run("MATCH (team:Team)-[:REGISTERED_FOR]->(:Tournament {id:$tournamentId}) WHERE team.id IN [$a,$b] RETURN count(DISTINCT team) AS n",params).single().get("n").asLong();
            if (registered != 2) throw new BusinessValidationException("Both teams must be registered in this tournament.");
            long id = tx.run("""
                MATCH (lock:GameHubCrudLock {id:'players-and-teams'}) OPTIONAL MATCH (m:Match)
                WITH lock, coalesce(max(m.id),0) AS highest
                SET lock.match_sequence = CASE WHEN coalesce(lock.match_sequence,0) > highest THEN lock.match_sequence+1 ELSE highest+1 END
                RETURN lock.match_sequence AS id
                """).single().get("id").asLong();
            params.put("id",id); params.put("format",request.format().name()); params.put("scheduledAt",request.scheduledAt());
            tx.run("""
                MATCH (t:Tournament {id:$tournamentId}), (a:Team {id:$a}), (b:Team {id:$b})
                CREATE (m:Match {id:$id, tournament_id:$tournamentId, team_a_id:$a, team_b_id:$b,
                                  format:$format, status:'SCHEDULED', scheduled_at:$scheduledAt, created_at:datetime()})
                CREATE (t)-[:HAS_MATCH]->(m), (m)-[:TEAM_A]->(a), (m)-[:TEAM_B]->(b)
                """,params).consume();
            return new MatchResponse(id,tournamentId,request.teamAId(),aName,request.teamBId(),bName,request.format(),MatchStatus.SCHEDULED,request.scheduledAt());
        });
    }
    private static TournamentResponse map(Record r) {
        return new TournamentResponse(r.get("id").asLong(), r.get("name").asString(), GraphDates.read(r.get("startDate")),
            GraphDates.read(r.get("endDate")), GraphDates.read(r.get("createdAt")));
    }
}
