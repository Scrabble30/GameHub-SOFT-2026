package com.gamehub.migrationlogic;

import static org.junit.jupiter.api.Assertions.*;

import com.gamehub.migrationlogic.graphdb.graphmappers.GraphNodeMapping;
import com.gamehub.migrationlogic.graphdb.graphmappers.GraphRelationshipMapping;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GraphNewEntitiesTests {
    private GraphRelationshipMapping edge(String type) {
        return GraphRelationshipMapping.ALL.stream().filter(mapping -> mapping.type().equals(type))
                .findFirst().orElseThrow();
    }

    @Test
    void newEntitiesUseTheirSqlIds() {
        for (String table : List.of("coaches", "venues", "patches", "items")) {
            var mapping = GraphNodeMapping.ALL.stream().filter(node -> node.table().equals(table))
                    .findFirst().orElseThrow();
            assertEquals("id", mapping.keys());
        }
    }

    @Test
    void coachPeriodsAndItemSlotsHaveDistinctRelationshipIdentities() {
        assertEquals(" {joined_at: row.joined_at}", edge("COACHED").identityPattern());
        assertEquals(" {item_slot: row.item_slot}", edge("USED_ITEM").identityPattern());
        assertTrue(edge("COACHED").storesRow());
        assertTrue(edge("USED_ITEM").storesRow());
        assertTrue(edge("USED_ITEM").from().contains("game_id: row.game_id, player_id: row.player_id"));
    }

    @Test
    void optionalVenueAndPatchOnlyCreateRelationshipsWhenPresent() {
        var withVenue = Map.<String, Object>of("id", 1L, "venue_id", 2L);
        var withPatch = Map.<String, Object>of("id", 1L, "patch_id", 3L);
        var without = Map.<String, Object>of("id", 2L);
        assertEquals(List.of(withVenue), edge("HELD_AT").rowsFor(List.of(withVenue, without)));
        assertEquals(List.of(withPatch), edge("PLAYED_ON").rowsFor(List.of(withPatch, without)));
        var coach = Map.<String, Object>of("joined_at", LocalDateTime.of(2025, 1, 1, 0, 0));
        assertEquals(List.of(coach), edge("COACHED").rowsFor(List.of(coach)));
    }
}
