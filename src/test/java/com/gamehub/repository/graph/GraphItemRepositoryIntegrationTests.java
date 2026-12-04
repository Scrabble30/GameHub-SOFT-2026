
package com.gamehub.repository.graph;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.neo4j.driver.Driver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.neo4j.test.autoconfigure.DataNeo4jTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.ItemRequest;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.testconfig.Neo4jTestConfiguration;

@DataNeo4jTest
@Import({
        Neo4jTestConfiguration.class,
        GraphItemRepository.class,
        GraphCrudSupport.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class GraphItemRepositoryIntegrationTests {

    @Autowired
    private GraphItemRepository itemRepository;

    @Autowired
    private Driver driver;

    @BeforeEach
    void cleanDatabase() {
        try (var session = driver.session()) {
            session.run("MATCH (n) DETACH DELETE n").consume();
        }
    }

    @Test
    void shouldManageItemsAndProtectUsedItemReferences() {

        // 1. Create an item with an external item ID.
        var request = new ItemRequest(
                1001,
                "Health Potion",
                "Restores health",
                50
        );

        var created = itemRepository.create(request);

        assertEquals(1001, created.externalItemId());
        assertEquals("Health Potion", created.name());
        assertEquals(50, created.goldCost());

        // 2. Retrieve the item.
        var retrieved = itemRepository.findById(created.id());

        assertTrue(retrieved.isPresent());
        assertEquals(created, retrieved.get());

        // 3. Verify that external item IDs must be unique.
        assertThrows(ResourceConflictException.class, () ->
                itemRepository.create(
                        new ItemRequest(
                                1001,
                                "Another Item",
                                "Duplicate external ID",
                                100
                        )
                )
        );

        // 4. Verify that an external item ID is optional.
        var itemWithoutExternalId = itemRepository.create(
                new ItemRequest(
                        null,
                        "Custom Item",
                        "No external ID",
                        25
                )
        );

        assertNull(itemWithoutExternalId.externalItemId());

        // 5. Create a PlayerGameStats node and connect it to the item.
        long gameId = 900001L;
        long playerId = 900002L;

        try (var session = driver.session()) {
            session.run("""
                    MATCH (i:Item {id: $itemId})
                    CREATE (stats:PlayerGameStats {
                        game_id: $gameId,
                        player_id: $playerId
                    })
                    CREATE (stats)-[:USED_ITEM {item_slot: 0}]->(i)
                    """,
                    Map.of(
                            "itemId", created.id(),
                            "gameId", gameId,
                            "playerId", playerId
                    )).consume();
        }

        // 6. Update the item and verify its relationship is preserved.
        var updated = itemRepository.update(
                created.id(),
                new ItemRequest(
                        1001,
                        "Greater Health Potion",
                        "Restores more health",
                        75
                )
        );

        assertEquals("Greater Health Potion", updated.name());
        assertEquals(75, updated.goldCost());

        try (var session = driver.session()) {
            long relationships = session.run("""
                    MATCH (:PlayerGameStats)-[r:USED_ITEM]->
                          (:Item {id: $itemId})
                    RETURN count(r) AS total
                    """,
                    Map.of("itemId", created.id()))
                    .single()
                    .get("total")
                    .asLong();

            assertEquals(1, relationships);
        }

        // 7. Verify that an item used in a game cannot be deleted.
        assertThrows(ResourceConflictException.class, () ->
                itemRepository.delete(created.id())
        );

        assertTrue(itemRepository.findById(created.id()).isPresent());

        // 8. Remove the test relationship and PlayerGameStats node.
        try (var session = driver.session()) {
            session.run("""
                    MATCH (stats:PlayerGameStats {
                        game_id: $gameId,
                        player_id: $playerId
                    })-[r:USED_ITEM]->(i:Item {id: $itemId})
                    DELETE r, stats
                    """,
                    Map.of(
                            "itemId", created.id(),
                            "gameId", gameId,
                            "playerId", playerId
                    )).consume();
        }

        // 9. Deletion should now succeed.
        itemRepository.delete(created.id());

        assertFalse(itemRepository.findById(created.id()).isPresent());

        // Also verify that an item without an external ID can be deleted.
        itemRepository.delete(itemWithoutExternalId.id());

        assertFalse(itemRepository.findById(itemWithoutExternalId.id()).isPresent());
    }
}
