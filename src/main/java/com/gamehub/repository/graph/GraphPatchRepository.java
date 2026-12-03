
package com.gamehub.repository.graph;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.TransactionContext;
import org.neo4j.driver.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.gamehub.dto.PatchRequest;
import com.gamehub.dto.PatchResponse;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;

@Repository
public class GraphPatchRepository {

    private final Driver driver;
    private final GraphCrudSupport crud;

    public GraphPatchRepository(Driver driver, GraphCrudSupport crud) {
        this.driver = driver;
        this.crud = crud;
    }

    // Find a patch by ID.
    public Optional<PatchResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run("""
                            MATCH (p:Patch {id: $id})
                            RETURN p.id AS id,
                                   p.version AS version,
                                   p.release_date AS releaseDate
                            """, Map.of("id", id))
                            .list(GraphPatchRepository::toResponse)
                            .stream()
                            .findFirst()
            );
        }
    }

    // Retrieve all patches using pagination.
    public Page<PatchResponse> findAll(Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        params.put("skip", pageable.getOffset());
        params.put("limit", pageable.getPageSize());

        String order = GraphSort.orderBy(
                pageable.getSort(),
                Map.of(
                        "id", "id",
                        "version", "version",
                        "releaseDate", "release_date"
                )
        );

        try (var session = driver.session()) {
            return session.executeRead(tx -> {

                long count = tx.run("""
                        MATCH (p:Patch)
                        RETURN count(p) AS total
                        """)
                        .single()
                        .get("total")
                        .asLong();

                var patches = tx.run("""
                        MATCH (p:Patch)
                        RETURN p.id AS id,
                               p.version AS version,
                               p.release_date AS releaseDate
                        ORDER BY 
                        """ + order + """
                        SKIP $skip
                        LIMIT $limit
                        """, params)
                        .list(GraphPatchRepository::toResponse);

                return new PageImpl<>(patches, pageable, count);
            });
        }
    }

    // Create a new patch.
    public PatchResponse create(PatchRequest request) {
        return crud.write(tx -> {

            String version = request.version().trim();

            checkDuplicateVersion(tx, version, null);

            long id = tx.run("""
                    MATCH (lock:GameHubCrudLock {id: 'players-and-teams'})
                    OPTIONAL MATCH (p:Patch)
                    WITH lock, coalesce(max(p.id), 0) AS highest
                    SET lock.patch_sequence =
                        CASE
                            WHEN coalesce(lock.patch_sequence, 0) > highest
                            THEN lock.patch_sequence + 1
                            ELSE highest + 1
                        END
                    RETURN lock.patch_sequence AS id
                    """)
                    .single()
                    .get("id")
                    .asLong();

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("version", version);
            params.put("releaseDate", request.releaseDate());

            return toResponse(tx.run("""
                    CREATE (p:Patch {
                        id: $id,
                        version: $version,
                        release_date: $releaseDate
                    })
                    RETURN p.id AS id,
                           p.version AS version,
                           p.release_date AS releaseDate
                    """, params).single());
        });
    }

    // Update an existing patch.
    public PatchResponse update(long id, PatchRequest request) {
        return crud.write(tx -> {

            String version = request.version().trim();

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);

            if (!tx.run("""
                    MATCH (p:Patch {id: $id})
                    RETURN p.id
                    """, params).hasNext()) {
                throw new ResourceNotFoundException(
                        "Patch with id " + id + " not found."
                );
            }

            checkDuplicateVersion(tx, version, id);

            params.put("version", version);
            params.put("releaseDate", request.releaseDate());

            return toResponse(tx.run("""
                    MATCH (p:Patch {id: $id})
                    SET p.version = $version,
                        p.release_date = $releaseDate
                    RETURN p.id AS id,
                           p.version AS version,
                           p.release_date AS releaseDate
                    """, params).single());
        });
    }

    // Delete a patch only when no game references it.
    public void delete(long id) {
        crud.write(tx -> {

            Map<String, Object> params = Map.of("id", id);

            if (!tx.run("""
                    MATCH (p:Patch {id: $id})
                    RETURN p.id
                    """, params).hasNext()) {
                throw new ResourceNotFoundException(
                        "Patch with id " + id + " not found."
                );
            }

            long references = tx.run("""
                    MATCH (g:Game)-[r:PLAYED_ON]->(p:Patch {id: $id})
                    RETURN count(r) AS total
                    """, params)
                    .single()
                    .get("total")
                    .asLong();

            if (references > 0) {
                throw new ResourceConflictException(
                        "The patch cannot be deleted because it is used by one or more games."
                );
            }

            tx.run("""
                    MATCH (p:Patch {id: $id})
                    DELETE p
                    """, params).consume();

            return null;
        });
    }

    // Check whether another patch already uses this version.
    private void checkDuplicateVersion(
            TransactionContext tx,
            String version,
            Long currentPatchId
    ) {
        var result = currentPatchId == null
                ? tx.run("""
                        MATCH (p:Patch)
                        WHERE p.version = $version
                        RETURN count(p) AS total
                        """, Map.of("version", version))
                : tx.run("""
                        MATCH (p:Patch)
                        WHERE p.version = $version
                          AND p.id <> $currentPatchId
                        RETURN count(p) AS total
                        """, Map.of(
                            "version", version,
                            "currentPatchId", currentPatchId
                        ));

        if (result.single().get("total").asLong() > 0) {
            throw new ResourceConflictException(
                    "A patch with version " + version + " already exists."
            );
        }
    }

    // Convert a Neo4j record into the API response DTO.
    private static PatchResponse toResponse(Record record) {
        Value releaseDateValue = record.get("releaseDate");

        LocalDate releaseDate = releaseDateValue.isNull()
                ? null
                : releaseDateValue.asLocalDate();

        return new PatchResponse(
                record.get("id").asLong(),
                record.get("version").asString(),
                releaseDate
        );
    }
}
