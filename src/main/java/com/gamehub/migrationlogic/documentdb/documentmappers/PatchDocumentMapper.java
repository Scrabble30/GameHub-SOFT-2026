package com.gamehub.migrationlogic.documentdb.documentmappers;

import java.util.List;

import org.springframework.stereotype.Component;

import com.gamehub.entity.document.PatchDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.date;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;

@Component
public class PatchDocumentMapper {

    public List<PatchDocument> mapAll(MySqlSnapshot snapshot) {
        return snapshot.tables().get("patches").stream().map(row ->
                new PatchDocument(
                        id(row, "id"),
                        string(row, "version"),
                        date(row, "release_date")
                )
        ).toList();
    }
}