package com.gamehub.migrationlogic.documentdb;

import com.gamehub.migrationlogic.MySqlSnapshot;
import com.gamehub.migrationlogic.documentdb.documentmappers.*;
import com.gamehub.repository.document.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Coordinates the migration of the MySQL snapshot to MongoDB.
 * Uses document mappers to prepare each type of document.
 * Saves the documents through their MongoDB repositories.
 */
@Service
@Profile("migrate-mongo")
@RequiredArgsConstructor
public class MongoMigrationService {
    private static final Logger log = LoggerFactory.getLogger(MongoMigrationService.class);
    private final PlayerDocumentRepository players;
    private final TeamDocumentRepository teams;
    private final ChampionDocumentRepository champions;
    private final TournamentDocumentRepository tournaments;
    private final MatchDocumentRepository matches;
    private final UserDocumentRepository users;
    private final PlayerDocumentMapper playerMapper;
    private final TeamDocumentMapper teamMapper;
    private final ChampionDocumentMapper championMapper;
    private final TournamentDocumentMapper tournamentMapper;
    private final MatchDocumentMapper matchMapper;
    private final UserDocumentMapper userMapper;

    public void migrate(MySqlSnapshot snapshot) {
        log.info("Starting MongoDB migration");
        log.info("Migrating players to MongoDB");
        var playerDocs = playerMapper.mapAll(snapshot);
        players.saveAll(playerDocs);
        log.info("Saved {} players", playerDocs.size());
        log.info("Migrating teams to MongoDB");
        var teamDocs = teamMapper.mapAll(snapshot);
        teams.saveAll(teamDocs);
        log.info("Saved {} teams", teamDocs.size());
        log.info("Migrating champions to MongoDB");
        var championDocs = championMapper.mapAll(snapshot);
        champions.saveAll(championDocs);
        log.info("Saved {} champions", championDocs.size());
        log.info("Migrating tournaments to MongoDB");
        var tournamentDocs = tournamentMapper.mapAll(snapshot);
        tournaments.saveAll(tournamentDocs);
        log.info("Saved {} tournaments", tournamentDocs.size());
        log.info("Migrating matches to MongoDB");
        var matchDocs = matchMapper.mapAll(snapshot);
        matches.saveAll(matchDocs);
        log.info("Saved {} matches", matchDocs.size());
        log.info("Migrating users to MongoDB");
        var userDocs = userMapper.mapAll(snapshot);
        users.saveAll(userDocs);
        log.info("Saved {} users", userDocs.size());
        log.info("MongoDB migration completed");
    }
}
