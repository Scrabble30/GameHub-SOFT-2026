package com.gamehub.migrationlogic.graphdb.graphmappers;

import java.util.List;
import java.util.Map;

/**
 * Lists the relationships to create between Neo4j nodes.
 * Defines their source rows, endpoints, and relationship types.
 * Also handles relationship properties and membership identity.
 */
public record GraphRelationshipMapping(String table, String from, String type, String to, boolean storesRow) {

    private static final String STATS = "PlayerGameStats {game_id: row.game_id, player_id: row.player_id}";
    private static final String ANALYSIS = "PlayerAnalysis {player_id: row.player_id, team_id: row.team_id}";
    public static final List<GraphRelationshipMapping> ALL = List.of(
        new GraphRelationshipMapping("team_players", "Player {id: row.player_id}", "MEMBER_OF", "Team {id: row.team_id}", true),
        new GraphRelationshipMapping("team_coaches", "Coach {id: row.coach_id}", "COACHED", "Team {id: row.team_id}", true),
        new GraphRelationshipMapping("tournaments", "Tournament {id: row.id}", "HELD_AT", "Venue {id: row.venue_id}", false),
        new GraphRelationshipMapping("games", "Game {id: row.id}", "PLAYED_ON", "Patch {id: row.patch_id}", false),
        new GraphRelationshipMapping("player_game_items", STATS, "USED_ITEM", "Item {id: row.item_id}", true),
        new GraphRelationshipMapping("player_ai_analysis", "Player {id: row.player_id}", "HAS_ANALYSIS", ANALYSIS, false),
        new GraphRelationshipMapping("player_ai_analysis", ANALYSIS, "FOR_TEAM", "Team {id: row.team_id}", false),
        new GraphRelationshipMapping("tournament_teams", "Team {id: row.team_id}", "REGISTERED_FOR", "Tournament {id: row.tournament_id}", true),
        new GraphRelationshipMapping("champions_has_champion_roles", "Champion {id: row.champions_id}", "HAS_ROLE", "ChampionRole {id: row.champion_roles_id}", true),
        new GraphRelationshipMapping("matches", "Tournament {id: row.tournament_id}", "HAS_MATCH", "Match {id: row.id}", false),
        new GraphRelationshipMapping("matches", "Match {id: row.id}", "TEAM_A", "Team {id: row.team_a_id}", false),
        new GraphRelationshipMapping("matches", "Match {id: row.id}", "TEAM_B", "Team {id: row.team_b_id}", false),
        new GraphRelationshipMapping("matches", "Match {id: row.id}", "WON_BY", "Team {id: row.winner_team_id}", false),
        new GraphRelationshipMapping("games", "Match {id: row.match_id}", "HAS_GAME", "Game {id: row.id}", false),
        new GraphRelationshipMapping("games", "Game {id: row.id}", "WON_BY", "Team {id: row.winner_team_id}", false),
        new GraphRelationshipMapping("player_game_stats", "Player {id: row.player_id}", "HAS_GAME_STATS", STATS, false),
        new GraphRelationshipMapping("player_game_stats", STATS, "FOR_GAME", "Game {id: row.game_id}", false),
        new GraphRelationshipMapping("player_game_stats", STATS, "REPRESENTED", "Team {id: row.team_id}", false),
        new GraphRelationshipMapping("player_game_stats", STATS, "PLAYED_CHAMPION", "Champion {id: row.champion_id}", false),
        new GraphRelationshipMapping("match_status_history", "Match {id: row.match_id}", "HAS_STATUS_CHANGE", "MatchStatusChange {id: row.id}", false),
        new GraphRelationshipMapping("player_statistics", "Player {id: row.player_id}", "HAS_STATISTICS", "PlayerStatistics {player_id: row.player_id}", false)
    );

    public List<Map<String, Object>> rowsFor(List<Map<String, Object>> rows) {
        String optionalKey = switch (type) {
            case "WON_BY" -> "winner_team_id";
            case "HELD_AT" -> "venue_id";
            case "PLAYED_ON" -> "patch_id";
            default -> null;
        };
        return optionalKey == null ? rows : rows.stream().filter(row -> row.containsKey(optionalKey)).toList();
    }

    public String identityPattern() {
        // A player can join the same team in several separate periods.
        return switch (type) {
            case "MEMBER_OF", "COACHED" -> " {joined_at: row.joined_at}";
            case "USED_ITEM" -> " {item_slot: row.item_slot}";
            default -> "";
        };
    }
}
