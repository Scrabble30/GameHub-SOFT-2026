package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;

import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.integer;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.time;
/**
 * Reads match data from the MySQL snapshot.
 * Builds MatchDocument objects for the migration.
 * The migration service passes the results to a MongoDB repository.
 */
@Component
public class MatchDocumentMapper {
    public List<MatchDocument> mapAll(MySqlSnapshot snapshot) {
        var games = snapshot.tables().get("games");
        var stats = snapshot.tables().get("player_game_stats");
        var history = snapshot.tables().get("match_status_history");
        return snapshot.tables().get("matches").stream().map(row -> {
            MatchDocument match = new MatchDocument();
            match.setId(id(row, "id"));
            match.setTournamentId(id(row, "tournament_id"));
            match.setTeamAId(id(row, "team_a_id"));
            match.setTeamBId(id(row, "team_b_id"));
            match.setFormat(string(row, "format"));
            match.setStatus(string(row, "status"));
            match.setWinnerTeamId(id(row, "winner_team_id"));
            match.setScheduledAt(time(row, "scheduled_at"));
            match.setCreatedAt(time(row, "created_at"));
            match.setGames(games.stream().filter(game -> id(game, "match_id").equals(match.getId())).map(game -> {
                MatchDocument.Game result = new MatchDocument.Game();
                result.setGameId(id(game, "id"));
                result.setGameNumber(integer(game, "game_number"));
                result.setWinnerTeamId(id(game, "winner_team_id"));
                result.setStartedAt(time(game, "started_at"));
                result.setEndedAt(time(game, "ended_at"));
                result.setCreatedAt(time(game, "created_at"));
                result.setPlayerStats(stats.stream().filter(stat -> id(stat, "game_id").equals(result.getGameId())).map(stat -> {
                    MatchDocument.PlayerGameStat item = new MatchDocument.PlayerGameStat();
                    item.setPlayerId(id(stat, "player_id"));
                    item.setTeamId(id(stat, "team_id"));
                    item.setChampionId(id(stat, "champion_id"));
                    item.setKills(integer(stat, "kills"));
                    item.setDeaths(integer(stat, "deaths"));
                    item.setAssists(integer(stat, "assists"));
                    return item;
                }).toList());
                return result;
            }).toList());
            match.setStatusHistory(history.stream().filter(item -> id(item, "match_id").equals(match.getId())).map(item -> {
                MatchDocument.MatchStatusHistory result = new MatchDocument.MatchStatusHistory();
                result.setHistoryId(id(item, "id"));
                result.setOldStatus(string(item, "old_status"));
                result.setNewStatus(string(item, "new_status"));
                result.setChangedAt(time(item, "changed_at"));
                return result;
            }).toList());
            return match;
        }).toList();
    }
}
