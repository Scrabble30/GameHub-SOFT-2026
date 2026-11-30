package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.PlayerDocument;
import java.math.BigDecimal;
/**
 * Reads player data from the MySQL snapshot.
 * Builds PlayerDocument objects for the migration.
 * The migration service passes the results to a MongoDB repository.
 */
@Component
public class PlayerDocumentMapper {
    public List<PlayerDocument> mapAll(MySqlSnapshot snapshot) {
        var memberships = snapshot.tables().get("team_players");
        var statistics = snapshot.tables().get("player_statistics");
        return snapshot.tables().get("players").stream().map(row -> {
            PlayerDocument player = new PlayerDocument();
            player.setId(id(row, "id"));
            player.setNickname(string(row, "nickname"));
            player.setCreatedAt(time(row, "created_at"));
            player.setTeamHistory(memberships.stream().filter(link -> id(link, "player_id").equals(player.getId()))
                    .map(link -> new PlayerDocument.TeamMembership(id(link, "team_id"), time(link, "joined_at"), time(link, "left_at"))).toList());
            statistics.stream().filter(stat -> id(stat, "player_id").equals(player.getId())).findFirst().ifPresent(stat -> {
                PlayerDocument.PlayerStatistics value = new PlayerDocument.PlayerStatistics();
                value.setGamesPlayed(integer(stat, "games_played"));
                value.setWins(integer(stat, "wins"));
                value.setLosses(integer(stat, "losses"));
                value.setWinRate((BigDecimal) stat.get("win_rate"));
                value.setUpdatedAt(time(stat, "updated_at"));
                player.setStatistics(value);
            });
            return player;
        }).toList();
    }
}
