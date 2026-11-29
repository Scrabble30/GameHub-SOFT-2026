package com.gamehub.migrationlogic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gamehub.migrationlogic.documentdb.MongoMigrationService;
import com.gamehub.migrationlogic.documentdb.documentmappers.ChampionDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.MatchDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.PlayerDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.TeamDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.TournamentDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.UserDocumentMapper;
import com.gamehub.repository.document.ChampionDocumentRepository;
import com.gamehub.repository.document.MatchDocumentRepository;
import com.gamehub.repository.document.PlayerDocumentRepository;
import com.gamehub.repository.document.TeamDocumentRepository;
import com.gamehub.repository.document.TournamentDocumentRepository;
import com.gamehub.repository.document.UserDocumentRepository;
import com.mongodb.client.MongoClients;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.support.MongoRepositoryFactory;

@EnabledIfEnvironmentVariable(named = "MIGRATION_TEST_MONGODB_URI", matches = ".+")
class MongoPartialMigrationIntegrationTests {
    private static final Logger log = LoggerFactory.getLogger(MongoPartialMigrationIntegrationTests.class);

    @Test
    void savedDocumentsRemainAfterFailureAndRerunCompletes() {
        String databaseName = "gamehub_migration_test_" + UUID.randomUUID().toString().replace("-", "");
        try (var client = MongoClients.create(System.getenv("MIGRATION_TEST_MONGODB_URI"))) {
            var mongo = new MongoTemplate(client, databaseName);
            var factory = new MongoRepositoryFactory(mongo);
            var players = factory.getRepository(PlayerDocumentRepository.class);
            var teams = factory.getRepository(TeamDocumentRepository.class);
            var failingTeams = mock(TeamDocumentRepository.class);
            when(failingTeams.saveAll(any())).thenThrow(new IllegalStateException("Simulated team save failure"));
            var champions = factory.getRepository(ChampionDocumentRepository.class);
            var tournaments = factory.getRepository(TournamentDocumentRepository.class);
            var matches = factory.getRepository(MatchDocumentRepository.class);
            var users = factory.getRepository(UserDocumentRepository.class);

            try {
                Map<String, List<Map<String, Object>>> tables = new HashMap<>();
                for (String name : List.of("team_players", "player_statistics", "champions", "champion_roles",
                        "champions_has_champion_roles", "tournaments", "tournament_teams", "matches", "games",
                        "player_game_stats", "match_status_history", "app_users")) {
                    tables.put(name, List.of());
                }
                tables.put("players", List.of(Map.of("id", 1L, "nickname", "Test player",
                        "created_at", LocalDateTime.of(2025, 1, 1, 0, 0))));
                tables.put("teams", List.of(Map.of("id", 1L, "name", "Test team", "short_name", "TT",
                        "created_at", LocalDateTime.of(2025, 1, 1, 0, 0))));
                var snapshot = new MySqlSnapshot(tables);

                var failingMigration = migration(players, failingTeams, champions, tournaments, matches, users);
                assertThrows(IllegalStateException.class, () -> failingMigration.migrate(snapshot));
                assertEquals(1, players.count());
                assertEquals(0, teams.count());
                log.info("Expected failure observed: one player remains, no teams saved");

                migration(players, teams, champions, tournaments, matches, users).migrate(snapshot);
                assertEquals(1, players.count());
                assertEquals(1, teams.count());
                log.info("Retry completed: one player and one team, without duplicates");
            } finally {
                mongo.getDb().drop();
            }
        }
    }

    private MongoMigrationService migration(PlayerDocumentRepository players, TeamDocumentRepository teams,
            ChampionDocumentRepository champions, TournamentDocumentRepository tournaments,
            MatchDocumentRepository matches, UserDocumentRepository users) {
        return new MongoMigrationService(players, teams, champions, tournaments, matches, users,
                new PlayerDocumentMapper(), new TeamDocumentMapper(), new ChampionDocumentMapper(),
                new TournamentDocumentMapper(), new MatchDocumentMapper(), new UserDocumentMapper());
    }
}
