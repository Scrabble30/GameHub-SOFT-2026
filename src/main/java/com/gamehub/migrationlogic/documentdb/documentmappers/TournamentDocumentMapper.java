package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.TournamentDocument;
import java.time.LocalDate;
/**
 * Reads tournament data from the MySQL snapshot.
 * Builds TournamentDocument objects for the migration.
 * The migration service passes the results to a MongoDB repository.
 */
@Component
public class TournamentDocumentMapper {
    public List<TournamentDocument> mapAll(MySqlSnapshot snapshot) {
        var links = snapshot.tables().get("tournament_teams");
        return snapshot.tables().get("tournaments").stream().map(row -> {
            var teams = links.stream().filter(link -> id(link, "tournament_id").equals(id(row, "id")))
                    .map(link -> new TournamentDocument.RegisteredTeam(id(link, "team_id"), time(link, "registered_at"))).toList();
            return new TournamentDocument(id(row, "id"), string(row, "name"), date(row, "start_date"),
                    date(row, "end_date"), time(row, "created_at"), teams);
        }).toList();
    }
}
