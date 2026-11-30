package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.TeamDocument;
/**
 * Reads team data from the MySQL snapshot.
 * Builds TeamDocument objects for the migration.
 * The migration service passes the results to a MongoDB repository.
 */
@Component
public class TeamDocumentMapper {
    public List<TeamDocument> mapAll(MySqlSnapshot snapshot) {
        return snapshot.tables().get("teams").stream().map(row -> new TeamDocument(
                id(row, "id"), string(row, "name"), string(row, "short_name"), time(row, "created_at"))).toList();
    }
}
