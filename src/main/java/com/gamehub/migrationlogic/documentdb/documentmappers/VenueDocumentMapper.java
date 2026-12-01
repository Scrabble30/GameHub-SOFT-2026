package com.gamehub.migrationlogic.documentdb.documentmappers;

import java.util.List;

import org.springframework.stereotype.Component;

import com.gamehub.entity.document.VenueDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.integer;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;

@Component
public class VenueDocumentMapper {

    public List<VenueDocument> mapAll(MySqlSnapshot snapshot) {
        return snapshot.tables().get("venues").stream().map(row ->
                new VenueDocument(
                        id(row, "id"),
                        string(row, "name"),
                        string(row, "city"),
                        string(row, "country"),
                        integer(row, "capacity")
                )
        ).toList();
    }
}