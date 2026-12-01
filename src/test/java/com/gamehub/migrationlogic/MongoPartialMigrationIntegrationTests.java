package com.gamehub.migrationlogic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gamehub.migrationlogic.documentdb.MongoMigrationService;
import com.gamehub.migrationlogic.documentdb.documentmappers.*;
import com.gamehub.repository.document.*;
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
            var coaches = factory.getRepository(CoachDocumentRepository.class);
            var venues = factory.getRepository(VenueDocumentRepository.class);
            var patches = factory.getRepository(PatchDocumentRepository.class);
            var items = factory.getRepository(ItemDocumentRepository.class);
            var playerAiAnalyses =
        factory.getRepository(PlayerAiAnalysisDocumentRepository.class);

            try {
                Map<String, List<Map<String, Object>>> tables = new HashMap<>();
                for (String name : List.of(
     "team_players",
        "player_statistics",
        "champions",
        "champion_roles",
        "champions_has_champion_roles",
        "tournaments",
        "tournament_teams",
        "matches",
        "games",
        "player_game_stats",
        "match_status_history",
        "app_users",

        "coaches",
        "team_coaches",
        "venues",
        "patches",
        "items",
        "player_game_items",
        "player_ai_analysis"
)) {
    tables.put(name, List.of());
}
                tables.put("players", List.of(Map.of("id", 1L, "nickname", "Test player",
                        "created_at", LocalDateTime.of(2025, 1, 1, 0, 0))));
                tables.put("teams", List.of(Map.of("id", 1L, "name", "Test team", "short_name", "TT",
                        "created_at", LocalDateTime.of(2025, 1, 1, 0, 0))));
                var snapshot = new MySqlSnapshot(tables);

                var failingMigration = migration(players, failingTeams, champions, tournaments, matches, users,coaches, venues, patches, items, playerAiAnalyses);
                assertThrows(IllegalStateException.class, () -> failingMigration.migrate(snapshot));
                assertEquals(1, players.count());
                assertEquals(0, teams.count());
                log.info("Expected failure observed: one player remains, no teams saved");

               migration(players, teams, champions, tournaments, matches, users,coaches, venues, patches, items, playerAiAnalyses).migrate(snapshot);
                assertEquals(1, players.count());
                assertEquals(1, teams.count());
                log.info("Retry completed: one player and one team, without duplicates");
            } finally {
                mongo.getDb().drop();
            }
        }
    }

   private MongoMigrationService migration(
        PlayerDocumentRepository players,
        TeamDocumentRepository teams,
        ChampionDocumentRepository champions,
        TournamentDocumentRepository tournaments,
        MatchDocumentRepository matches,
        UserDocumentRepository users,
        CoachDocumentRepository coaches,
        VenueDocumentRepository venues,
        PatchDocumentRepository patches,
        ItemDocumentRepository items,
        PlayerAiAnalysisDocumentRepository playerAiAnalyses
) {
    return new MongoMigrationService( players,teams,champions,tournaments,matches,users,coaches,venues,patches,items,playerAiAnalyses,
            new PlayerDocumentMapper(),
            new TeamDocumentMapper(),
            new ChampionDocumentMapper(),
            new TournamentDocumentMapper(),
            new MatchDocumentMapper(),
            new UserDocumentMapper(),

            new CoachDocumentMapper(),
            new VenueDocumentMapper(),
            new PatchDocumentMapper(),
            new ItemDocumentMapper(),
            new PlayerAiAnalysisDocumentMapper()
    );
}
}
