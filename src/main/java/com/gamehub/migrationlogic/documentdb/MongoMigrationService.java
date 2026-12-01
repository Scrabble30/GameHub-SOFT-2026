package com.gamehub.migrationlogic.documentdb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import com.gamehub.migrationlogic.MySqlSnapshot;
import com.gamehub.migrationlogic.documentdb.documentmappers.ChampionDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.CoachDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.ItemDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.MatchDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.PatchDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.PlayerAiAnalysisDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.PlayerDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.TeamDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.TournamentDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.UserDocumentMapper;
import com.gamehub.migrationlogic.documentdb.documentmappers.VenueDocumentMapper;
import com.gamehub.repository.document.ChampionDocumentRepository;
import com.gamehub.repository.document.CoachDocumentRepository;
import com.gamehub.repository.document.ItemDocumentRepository;
import com.gamehub.repository.document.MatchDocumentRepository;
import com.gamehub.repository.document.PatchDocumentRepository;
import com.gamehub.repository.document.PlayerAiAnalysisDocumentRepository;
import com.gamehub.repository.document.PlayerDocumentRepository;
import com.gamehub.repository.document.TeamDocumentRepository;
import com.gamehub.repository.document.TournamentDocumentRepository;
import com.gamehub.repository.document.UserDocumentRepository;
import com.gamehub.repository.document.VenueDocumentRepository;

import lombok.RequiredArgsConstructor;

/**
 * Coordinates the migration of the MySQL snapshot to MongoDB.
 * Uses document mappers to prepare each type of document.
 * Saves the documents through their MongoDB repositories.
 */
@Service
@Profile("migrate-mongo")
@RequiredArgsConstructor
public class MongoMigrationService {

    private static final Logger log =
            LoggerFactory.getLogger(MongoMigrationService.class);

    // MongoDB repositories
    private final PlayerDocumentRepository players;
    private final TeamDocumentRepository teams;
    private final ChampionDocumentRepository champions;
    private final TournamentDocumentRepository tournaments;
    private final MatchDocumentRepository matches;
    private final UserDocumentRepository users;

    private final CoachDocumentRepository coaches;
    private final VenueDocumentRepository venues;
    private final PatchDocumentRepository patches;
    private final ItemDocumentRepository items;
    private final PlayerAiAnalysisDocumentRepository playerAiAnalyses;

    // Document mappers
    private final PlayerDocumentMapper playerMapper;
    private final TeamDocumentMapper teamMapper;
    private final ChampionDocumentMapper championMapper;
    private final TournamentDocumentMapper tournamentMapper;
    private final MatchDocumentMapper matchMapper;
    private final UserDocumentMapper userMapper;

    private final CoachDocumentMapper coachMapper;
    private final VenueDocumentMapper venueMapper;
    private final PatchDocumentMapper patchMapper;
    private final ItemDocumentMapper itemMapper;
    private final PlayerAiAnalysisDocumentMapper playerAiAnalysisMapper;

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

        log.info("Migrating coaches to MongoDB");
        var coachDocs = coachMapper.mapAll(snapshot);
        coaches.saveAll(coachDocs);
        log.info("Saved {} coaches", coachDocs.size());

        log.info("Migrating venues to MongoDB");
        var venueDocs = venueMapper.mapAll(snapshot);
        venues.saveAll(venueDocs);
        log.info("Saved {} venues", venueDocs.size());

        log.info("Migrating patches to MongoDB");
        var patchDocs = patchMapper.mapAll(snapshot);
        patches.saveAll(patchDocs);
        log.info("Saved {} patches", patchDocs.size());

        log.info("Migrating items to MongoDB");
        var itemDocs = itemMapper.mapAll(snapshot);
        items.saveAll(itemDocs);
        log.info("Saved {} items", itemDocs.size());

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

        log.info("Migrating player AI analyses to MongoDB");
        var analysisDocs = playerAiAnalysisMapper.mapAll(snapshot);
        playerAiAnalyses.saveAll(analysisDocs);
        log.info("Saved {} player AI analyses", analysisDocs.size());

        log.info("MongoDB migration completed");
    }
}