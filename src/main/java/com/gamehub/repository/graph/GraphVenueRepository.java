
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

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;

@Repository
public class GraphVenueRepository {

    private final Driver driver;
    private final GraphCrudSupport crud;

    public GraphVenueRepository(Driver driver, GraphCrudSupport crud) {
        this.driver = driver;
        this.crud = crud;
    }

    // Find a venue by ID.
    public Optional<VenueResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run("""
                            MATCH (v:Venue {id: $id})
                            RETURN v.id AS id,
                                   v.name AS name,
                                   v.city AS city,
                                   v.country AS country,
                                   v.capacity AS capacity
                            """, Map.of("id", id))
                            .list(GraphVenueRepository::toResponse)
                            .stream()
                            .findFirst()
            );
        }
    }

    // Retrieve all venues using pagination.
    public Page<VenueResponse> findAll(Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        params.put("skip", pageable.getOffset());
        params.put("limit", pageable.getPageSize());

        String order = GraphSort.orderBy(
                pageable.getSort(),
                Map.of(
                        "id", "id",
                        "name", "name",
                        "city", "city",
                        "country", "country",
                        "capacity", "capacity"
                )
        );

        try (var session = driver.session()) {
            return session.executeRead(tx -> {

                long count = tx.run("""
                        MATCH (v:Venue)
                        RETURN count(v) AS total
                        """)
                        .single()
                        .get("total")
                        .asLong();

                var venues = tx.run("""
                        MATCH (v:Venue)
                        RETURN v.id AS id,
                               v.name AS name,
                               v.city AS city,
                               v.country AS country,
                               v.capacity AS capacity
                        ORDER BY
                        """ + order + """
                        SKIP $skip
                        LIMIT $limit
                        """, params)
                        .list(GraphVenueRepository::toResponse);

                return new PageImpl<>(venues, pageable, count);
            });
        }
    }

    // Create a venue.
    public VenueResponse create(VenueRequest request) {
        return crud.write(tx -> {

            long id = tx.run("""
                    MATCH (lock:GameHubCrudLock {id: 'players-and-teams'})
                    OPTIONAL MATCH (v:Venue)
                    WITH lock, coalesce(max(v.id), 0) AS highest
                    SET lock.venue_sequence =
                        CASE
                            WHEN coalesce(lock.venue_sequence, 0) > highest
                            THEN lock.venue_sequence + 1
                            ELSE highest + 1
                        END
                    RETURN lock.venue_sequence AS id
                    """)
                    .single()
                    .get("id")
                    .asLong();

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("name", request.name().trim());
            params.put("city", request.city().trim());
            params.put("country", request.country().trim());
            params.put("capacity", request.capacity());

            return toResponse(tx.run("""
                    CREATE (v:Venue {
                        id: $id,
                        name: $name,
                        city: $city,
                        country: $country,
                        capacity: $capacity
                    })
                    RETURN v.id AS id,
                           v.name AS name,
                           v.city AS city,
                           v.country AS country,
                           v.capacity AS capacity
                    """, params).single());
        });
    }

    // Update an existing venue.
    public VenueResponse update(long id, VenueRequest request) {
        return crud.write(tx -> {

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("name", request.name().trim());
            params.put("city", request.city().trim());
            params.put("country", request.country().trim());
            params.put("capacity", request.capacity());

            var result = tx.run("""
                    MATCH (v:Venue {id: $id})
                    SET v.name = $name,
                        v.city = $city,
                        v.country = $country,
                        v.capacity = $capacity
                    RETURN v.id AS id,
                           v.name AS name,
                           v.city AS city,
                           v.country AS country,
                           v.capacity AS capacity
                    """, params);

            if (!result.hasNext()) {
                throw new ResourceNotFoundException(
                        "Venue with id " + id + " not found."
                );
            }

            return toResponse(result.single());
        });
    }

    // Delete a venue only when no tournament references it.
    public void delete(long id) {
        crud.write(tx -> {

            Map<String, Object> params = Map.of("id", id);

            if (!tx.run("""
                    MATCH (v:Venue {id: $id})
                    RETURN v.id
                    """, params).hasNext()) {
                throw new ResourceNotFoundException(
                        "Venue with id " + id + " not found."
                );
            }

            long relationships = tx.run("""
                    MATCH (v:Venue {id: $id})-[r]-()
                    RETURN count(r) AS total
                    """, params)
                    .single()
                    .get("total")
                    .asLong();

            if (relationships > 0) {
                throw new ResourceConflictException(
                        "The venue cannot be deleted because it is used by one or more tournaments."
                );
            }

            tx.run("""
                    MATCH (v:Venue {id: $id})
                    DELETE v
                    """, params).consume();

            return null;
        });
    }

    // Convert a Neo4j record into the API response DTO.
   private static VenueResponse toResponse(Record record) {
    var capacityValue = record.get("capacity");

    Integer capacity = capacityValue.isNull()
            ? null
            : capacityValue.asInt();

    return new VenueResponse(
            record.get("id").asLong(),
            record.get("name").asString(),
            record.get("city").asString(),
            record.get("country").asString(),
            capacity
    );
}
    }

