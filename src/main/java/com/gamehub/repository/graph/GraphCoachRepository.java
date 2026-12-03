
package com.gamehub.repository.graph;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.gamehub.dto.CoachRequest;
import com.gamehub.dto.CoachResponse;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;

@Repository
public class GraphCoachRepository {

    private final Driver driver;
    private final GraphCrudSupport crud;

    public GraphCoachRepository(Driver driver, GraphCrudSupport crud) {
        this.driver = driver;
        this.crud = crud;
    }

    // Find a coach by ID.
    public Optional<CoachResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run("""
                            MATCH (c:Coach {id: $id})
                            RETURN c.id AS id,
                                   c.name AS name,
                                   c.nickname AS nickname,
                                   c.nationality AS nationality
                            """, Map.of("id", id))
                            .list(GraphCoachRepository::toResponse)
                            .stream()
                            .findFirst()
            );
        }
    }

    // Retrieve all coaches using pagination.
    public Page<CoachResponse> findAll(Pageable pageable) {
        var params = new HashMap<String, Object>();
        params.put("skip", pageable.getOffset());
        params.put("limit", pageable.getPageSize());

        String order = GraphSort.orderBy(
                pageable.getSort(),
                Map.of(
                        "id", "id",
                        "name", "name",
                        "nickname", "nickname",
                        "nationality", "nationality"
                )
        );

        try (var session = driver.session()) {
            return session.executeRead(tx -> {

                long count = tx.run("""
                        MATCH (c:Coach)
                        RETURN count(c) AS total
                        """)
                        .single()
                        .get("total")
                        .asLong();

                var coaches = tx.run("""
                        MATCH (c:Coach)
                        RETURN c.id AS id,
                               c.name AS name,
                               c.nickname AS nickname,
                               c.nationality AS nationality
                        ORDER BY
                        """ + order + """
                        SKIP $skip
                        LIMIT $limit
                        """, params)
                        .list(GraphCoachRepository::toResponse);

                return new PageImpl<>(coaches, pageable, count);
            });
        }
    }

    // Create a coach.
    public CoachResponse create(CoachRequest request) {
        return crud.write(tx -> {

            long id = tx.run("""
                    MATCH (lock:GameHubCrudLock {id: 'players-and-teams'})
                    OPTIONAL MATCH (c:Coach)
                    WITH lock, coalesce(max(c.id), 0) AS highest
                    SET lock.coach_sequence =
                        CASE
                            WHEN coalesce(lock.coach_sequence, 0) > highest
                            THEN lock.coach_sequence + 1
                            ELSE highest + 1
                        END
                    RETURN lock.coach_sequence AS id
                    """)
                    .single()
                    .get("id")
                    .asLong();

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("name", request.name());
            params.put("nickname", request.nickname());
            params.put("nationality", request.nationality());

            return toResponse(tx.run("""
                    CREATE (c:Coach {
                        id: $id,
                        name: $name,
                        nickname: $nickname,
                        nationality: $nationality
                    })
                    RETURN c.id AS id,
                           c.name AS name,
                           c.nickname AS nickname,
                           c.nationality AS nationality
                    """, params).single());
        });
    }

    // Update an existing coach.
    public CoachResponse update(long id, CoachRequest request) {
        return crud.write(tx -> {

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("name", request.name());
            params.put("nickname", request.nickname());
            params.put("nationality", request.nationality());

            var result = tx.run("""
                    MATCH (c:Coach {id: $id})
                    SET c.name = $name,
                        c.nickname = $nickname,
                        c.nationality = $nationality
                    RETURN c.id AS id,
                           c.name AS name,
                           c.nickname AS nickname,
                           c.nationality AS nationality
                    """, params);

            if (!result.hasNext()) {
                throw new ResourceNotFoundException(
                        "Coach with id " + id + " not found."
                );
            }

            return toResponse(result.single());
        });
    }

    // Delete a coach only when they have no team history.
    public void delete(long id) {
        crud.write(tx -> {

            Map<String, Object> params = Map.of("id", id);

            if (!tx.run("""
                    MATCH (c:Coach {id: $id})
                    RETURN c.id
                    """, params).hasNext()) {
                throw new ResourceNotFoundException(
                        "Coach with id " + id + " not found."
                );
            }

            long relationships = tx.run("""
                    MATCH (c:Coach {id: $id})-[r]-()
                    RETURN count(r) AS total
                    """, params)
                    .single()
                    .get("total")
                    .asLong();

            if (relationships > 0) {
                throw new ResourceConflictException(
                        "The coach cannot be deleted because they have team history."
                );
            }

            tx.run("""
                    MATCH (c:Coach {id: $id})
                    DELETE c
                    """, params).consume();

            return null;
        });
    }

    // Convert a Neo4j record into the API response DTO.
    private static CoachResponse toResponse(Record record) {
        return new CoachResponse(
                record.get("id").asLong(),
                record.get("name").asString(),
                record.get("nickname").asString(null),
                record.get("nationality").asString(null)
        );
    }
}
