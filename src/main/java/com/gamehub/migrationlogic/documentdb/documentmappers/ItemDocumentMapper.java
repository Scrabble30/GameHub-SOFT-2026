package com.gamehub.migrationlogic.documentdb.documentmappers;

import java.util.List;

import org.springframework.stereotype.Component;

import com.gamehub.entity.document.ItemDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.integer;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;

@Component
public class ItemDocumentMapper {

    public List<ItemDocument> mapAll(MySqlSnapshot snapshot) {
        return snapshot.tables().get("items").stream().map(row ->
                new ItemDocument(
                        id(row, "id"),
                        integer(row, "external_item_id"),
                        string(row, "name"),
                        string(row, "description"),
                        integer(row, "gold_cost")
                )
        ).toList();
    }
}