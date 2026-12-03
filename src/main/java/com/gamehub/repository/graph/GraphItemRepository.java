
package com.gamehub.repository.graph;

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
import org.neo4j.driver.TransactionContext;
import com.gamehub.dto.ItemRequest;
import com.gamehub.dto.ItemResponse;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;

@Repository
public class GraphItemRepository {

    private final Driver driver;
    private final GraphCrudSupport crud;

    public GraphItemRepository(Driver driver, GraphCrudSupport crud) {
        this.driver = driver;
        this.crud = crud;
    }

    // Find an item by ID.
    public Optional<ItemResponse> findById(long id) {
        try (var session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run("""
                            MATCH (i:Item {id: $id})
                            RETURN i.id AS id,
                                   i.external_item_id AS externalItemId,
                                   i.name AS name,
                                   i.description AS description,
                                   i.gold_cost AS goldCost
                            """, Map.of("id", id))
                            .list(GraphItemRepository::toResponse)
                            .stream()
                            .findFirst()
            );
        }
    }

    // Retrieve all items using pagination.
    public Page<ItemResponse> findAll(Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        params.put("skip", pageable.getOffset());
        params.put("limit", pageable.getPageSize());

        String order = GraphSort.orderBy(
                pageable.getSort(),
                Map.of(
                        "id", "id",
                        "externalItemId", "externalItemId",
                        "name", "name",
                        "goldCost", "goldCost"
                )
        );

        try (var session = driver.session()) {
            return session.executeRead(tx -> {

                long count = tx.run("""
                        MATCH (i:Item)
                        RETURN count(i) AS total
                        """)
                        .single()
                        .get("total")
                        .asLong();

                var items = tx.run("""
                        MATCH (i:Item)
                        RETURN i.id AS id,
                               i.external_item_id AS externalItemId,
                               i.name AS name,
                               i.description AS description,
                               i.gold_cost AS goldCost
                        ORDER BY
                        """ + order + """
                        SKIP $skip
                        LIMIT $limit
                        """, params)
                        .list(GraphItemRepository::toResponse);

                return new PageImpl<>(items, pageable, count);
            });
        }
    }

    // Create a new item.
    public ItemResponse create(ItemRequest request) {
        return crud.write(tx -> {

            checkExternalItemId(tx, request.externalItemId(), null);

            long id = tx.run("""
                    MATCH (lock:GameHubCrudLock {id:'players-and-teams'})
                    OPTIONAL MATCH (i:Item)
                    WITH lock, coalesce(max(i.id), 0) AS highest
                    SET lock.item_sequence =
                        CASE
                            WHEN coalesce(lock.item_sequence, 0) > highest
                            THEN lock.item_sequence + 1
                            ELSE highest + 1
                        END
                    RETURN lock.item_sequence AS id
                    """)
                    .single()
                    .get("id")
                    .asLong();

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            params.put("externalItemId", request.externalItemId());
            params.put("name", request.name().trim());
            params.put("description", request.description());
            params.put("goldCost", request.goldCost());

            return toResponse(tx.run("""
                    CREATE (i:Item {
                        id: $id,
                        external_item_id: $externalItemId,
                        name: $name,
                        description: $description,
                        gold_cost: $goldCost
                    })
                    RETURN i.id AS id,
                           i.external_item_id AS externalItemId,
                           i.name AS name,
                           i.description AS description,
                           i.gold_cost AS goldCost
                    """, params).single());
        });
    }

    // Update an existing item.
    public ItemResponse update(long id, ItemRequest request) {
        return crud.write(tx -> {

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);

            if (!tx.run("""
                    MATCH (i:Item {id: $id})
                    RETURN i.id
                    """, params).hasNext()) {
                throw new ResourceNotFoundException(
                        "Item with id " + id + " not found."
                );
            }

            checkExternalItemId(tx, request.externalItemId(), id);

            params.put("externalItemId", request.externalItemId());
            params.put("name", request.name().trim());
            params.put("description", request.description());
            params.put("goldCost", request.goldCost());

            return toResponse(tx.run("""
                    MATCH (i:Item {id: $id})
                    SET i.external_item_id = $externalItemId,
                        i.name = $name,
                        i.description = $description,
                        i.gold_cost = $goldCost
                    RETURN i.id AS id,
                           i.external_item_id AS externalItemId,
                           i.name AS name,
                           i.description AS description,
                           i.gold_cost AS goldCost
                    """, params).single());
        });
    }

    // Delete an item only when no player game record references it.
    public void delete(long id) {
        crud.write(tx -> {

            Map<String, Object> params = Map.of("id", id);

            if (!tx.run("""
                    MATCH (i:Item {id: $id})
                    RETURN i.id
                    """, params).hasNext()) {
                throw new ResourceNotFoundException(
                        "Item with id " + id + " not found."
                );
            }

            long references = tx.run("""
                    MATCH (:PlayerGameStats)-[r:USED_ITEM]->(i:Item {id: $id})
                    RETURN count(r) AS total
                    """, params)
                    .single()
                    .get("total")
                    .asLong();

            if (references > 0) {
                throw new ResourceConflictException(
                        "The item cannot be deleted because it is used by one or more player game records."
                );
            }

            tx.run("""
                    MATCH (i:Item {id: $id})
                    DELETE i
                    """, params).consume();

            return null;
        });
    }

    // Check whether an external item ID is already assigned to another item.
    
private void checkExternalItemId(
        TransactionContext tx,
        Integer externalItemId,
        Long currentItemId
) {
    if (externalItemId == null) {
        return;
    }

    var result = currentItemId == null
            ? tx.run("""
                    MATCH (i:Item)
                    WHERE i.external_item_id = $externalItemId
                    RETURN count(i) AS total
                    """, Map.of("externalItemId", externalItemId))
            : tx.run("""
                    MATCH (i:Item)
                    WHERE i.external_item_id = $externalItemId
                      AND i.id <> $currentItemId
                    RETURN count(i) AS total
                    """, Map.of(
                        "externalItemId", externalItemId,
                        "currentItemId", currentItemId
                    ));

    if (result.single().get("total").asLong() > 0) {
        throw new ResourceConflictException(
                "An item with external id " + externalItemId + " already exists."
        );
    }
}


    // Convert a Neo4j record into the API response DTO.
    private static ItemResponse toResponse(Record record) {
        Value externalItemIdValue = record.get("externalItemId");
        Integer externalItemId = externalItemIdValue.isNull()
                ? null
                : externalItemIdValue.asInt();

        return new ItemResponse(
                record.get("id").asLong(),
                externalItemId,
                record.get("name").asString(),
                record.get("description").asString(null),
                record.get("goldCost").asInt()
        );
    }
}
