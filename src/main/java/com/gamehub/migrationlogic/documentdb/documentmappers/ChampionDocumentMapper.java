package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.ChampionDocument;
import java.time.LocalDate;
/**
 * Reads champion data from the MySQL snapshot.
 * Builds ChampionDocument objects for the migration.
 * The migration service passes the results to a MongoDB repository.
 */
@Component
public class ChampionDocumentMapper {
    public List<ChampionDocument> mapAll(MySqlSnapshot snapshot) {
        var roles = snapshot.tables().get("champion_roles");
        var links = snapshot.tables().get("champions_has_champion_roles");
        return snapshot.tables().get("champions").stream().map(row -> {
            var mappedRoles = links.stream().filter(link -> id(link, "champions_id").equals(id(row, "id")))
                    .map(link -> roles.stream().filter(role -> id(role, "id").equals(id(link, "champion_roles_id")))
                            .findFirst().orElseThrow()).map(role -> new ChampionDocument.ChampionRole(
                                    id(role, "id"), string(role, "name"))).toList();
            return new ChampionDocument(id(row, "id"), string(row, "name"), (LocalDate) row.get("released_at"), mappedRoles);
        }).toList();
    }
}
