package com.gamehub.migrationlogic;

import static org.junit.jupiter.api.Assertions.*;

import com.gamehub.migrationlogic.documentdb.documentmappers.TournamentDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.UserDocumentMapper;
import com.gamehub.migrationlogic.graphdb.graphmappers.GraphPropertyMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SnapshotMappingTests {
    @Test
    void bothTargetsPreserveTheExistingPasswordHash() {
        var user = Map.<String, Object>of("id", 1L, "email", "user@example.com",
                "password_hash", "test-hash", "role", "USER", "is_enabled", true,
                "created_at", LocalDateTime.of(2025, 1, 1, 0, 0));
        var snapshot = new MySqlSnapshot(Map.of("app_users", List.of(user)));
        assertEquals("test-hash", new UserDocumentMapper().mapAll(snapshot).get(0).getPasswordHash());
        assertEquals("test-hash", new GraphPropertyMapper().mapAll(snapshot).get("app_users").get(0).get("password_hash"));
    }

    @Test
    void tournamentDatetimeIsConvertedToDocumentDate() {
        var tournament = Map.<String, Object>of("id", 1L, "name", "Cup",
                "start_date", LocalDateTime.of(2025, 5, 6, 12, 30));
        var snapshot = new MySqlSnapshot(Map.of("tournaments", List.of(tournament), "tournament_teams", List.of()));
        assertEquals(LocalDate.of(2025, 5, 6), new TournamentDocumentMapper().mapAll(snapshot).get(0).getStartDate());
    }
}
