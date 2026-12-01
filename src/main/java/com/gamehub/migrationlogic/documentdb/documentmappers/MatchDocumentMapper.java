package com.gamehub.migrationlogic.documentdb.documentmappers;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.gamehub.entity.document.MatchDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.date;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.integer;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.time;

@Component
public class MatchDocumentMapper {

    public List<MatchDocument> mapAll(MySqlSnapshot snapshot) {

        var games = snapshot.tables().get("games");
        var stats = snapshot.tables().get("player_game_stats");
        var history = snapshot.tables().get("match_status_history");
        var playerItems = snapshot.tables().get("player_game_items");

        // Create lookup maps for patches and items.
        // This avoids repeatedly searching their entire tables.
        Map<Long, Map<String, Object>> patchesById =
                snapshot.tables().get("patches").stream()
                        .collect(Collectors.toMap(
                                row -> id(row, "id"),
                                Function.identity()
                        ));

        Map<Long, Map<String, Object>> itemsById =
                snapshot.tables().get("items").stream()
                        .collect(Collectors.toMap(
                                row -> id(row, "id"),
                                Function.identity()
                        ));

        return snapshot.tables().get("matches").stream().map(row -> {

            MatchDocument match = new MatchDocument();

            Long matchId = id(row, "id");

            match.setId(matchId);
            match.setTournamentId(id(row, "tournament_id"));
            match.setTeamAId(id(row, "team_a_id"));
            match.setTeamBId(id(row, "team_b_id"));
            match.setFormat(string(row, "format"));
            match.setStatus(string(row, "status"));
            match.setWinnerTeamId(id(row, "winner_team_id"));
            match.setScheduledAt(time(row, "scheduled_at"));
            match.setCreatedAt(time(row, "created_at"));

            // Map the games belonging to this match.
            match.setGames(games.stream()
                    .filter(game -> Objects.equals(
                            id(game, "match_id"), matchId))
                    .map(game -> {

                        MatchDocument.Game result =
                                new MatchDocument.Game();

                        Long gameId = id(game, "id");

                        result.setGameId(gameId);
                        result.setGameNumber(integer(game, "game_number"));
                        result.setWinnerTeamId(id(game, "winner_team_id"));
                        result.setStartedAt(time(game, "started_at"));
                        result.setEndedAt(time(game, "ended_at"));
                        result.setCreatedAt(time(game, "created_at"));

                        // Map the patch used in this particular game.
                        Long patchId = id(game, "patch_id");

                        result.setPatchId(patchId);

                        Map<String, Object> patchRow =
                                patchesById.get(patchId);

                        if (patchRow != null) {
                            result.setPatch(
                                    new MatchDocument.PatchReference(
                                            patchId,
                                            string(patchRow, "version"),
                                            date(patchRow, "release_date")
                                    )
                            );
                        }

                        // Map the player statistics belonging to this game.
                        result.setPlayerStats(stats.stream()
                                .filter(stat -> Objects.equals(
                                        id(stat, "game_id"), gameId))
                                .map(stat -> {

                                    MatchDocument.PlayerGameStat playerStat =
                                            new MatchDocument.PlayerGameStat();

                                    Long playerId = id(stat, "player_id");

                                    playerStat.setPlayerId(playerId);
                                    playerStat.setTeamId(id(stat, "team_id"));
                                    playerStat.setChampionId(id(stat, "champion_id"));
                                    playerStat.setKills(integer(stat, "kills"));
                                    playerStat.setDeaths(integer(stat, "deaths"));
                                    playerStat.setAssists(integer(stat, "assists"));

                                    // Find the items used by this player
                                    // in this specific game.
                                    List<MatchDocument.PlayerGameStat.ItemSelection>
                                            itemSelections = playerItems.stream()
                                            .filter(link ->
                                                    Objects.equals(
                                                            id(link, "game_id"),
                                                            gameId
                                                    )
                                                    &&
                                                    Objects.equals(
                                                            id(link, "player_id"),
                                                            playerId
                                                    )
                                            )
                                            .map(link -> {

                                                Long itemId = id(link, "item_id");

                                                Map<String, Object> itemRow =
                                                        itemsById.get(itemId);

                                                if (itemRow == null) {
                                                    throw new IllegalStateException(
                                                            "Item " + itemId +
                                                            " referenced by game " +
                                                            gameId +
                                                            " could not be found"
                                                    );
                                                }

                                                return new MatchDocument.PlayerGameStat.ItemSelection(
                                                        itemId,
                                                        integer(link, "item_slot"),
                                                        integer(itemRow, "external_item_id"),
                                                        string(itemRow, "name"),
                                                        integer(itemRow, "gold_cost")
                                                );
                                            })
                                            .toList();

                                    playerStat.setItems(itemSelections);

                                    return playerStat;
                                })
                                .toList());

                        return result;
                    })
                    .toList());

            // Map match status history.
            match.setStatusHistory(history.stream()
                    .filter(item -> Objects.equals(
                            id(item, "match_id"), matchId))
                    .map(item -> {

                        MatchDocument.MatchStatusHistory result =
                                new MatchDocument.MatchStatusHistory();

                        result.setHistoryId(id(item, "id"));
                        result.setOldStatus(string(item, "old_status"));
                        result.setNewStatus(string(item, "new_status"));
                        result.setChangedAt(time(item, "changed_at"));

                        return result;
                    })
                    .toList());

            return match;

        }).toList();
    }
}