package com.gamehub.migrationlogic.documentdb.documentmappers;

import java.util.List;

import org.springframework.stereotype.Component;

import com.gamehub.entity.document.PlayerAiAnalysisDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.time;

@Component
public class PlayerAiAnalysisDocumentMapper {

    public List<PlayerAiAnalysisDocument> mapAll(MySqlSnapshot snapshot) {
        return snapshot.tables().get("player_ai_analysis").stream().map(row ->
                new PlayerAiAnalysisDocument(
                        id(row, "player_id"),
                        id(row, "team_id"),
                        string(row, "question"),
                        string(row, "analysis"),
                        time(row, "generated_at")
                )
        ).toList();
    }

    
}