package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.entity.document.CoachDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;

@Component
public class CoachDocumentMapper {

    public List<CoachDocument> mapAll(MySqlSnapshot snapshot) {
        var memberships = snapshot.tables().get("team_coaches");

        return snapshot.tables().get("coaches").stream().map(row -> {
            CoachDocument coach = new CoachDocument();

            coach.setId(id(row, "id"));
            coach.setName(string(row, "name"));
            coach.setNickname(string(row, "nickname"));
            coach.setNationality(string(row, "nationality"));

            coach.setTeamHistory(
                    memberships.stream()
                            .filter(link -> id(link, "coach_id")
                                    .equals(coach.getId()))
                            .map(link -> new CoachDocument.TeamMembership(
                                    id(link, "team_id"),
                                    time(link, "joined_at"),
                                    time(link, "left_at")
                            ))
                            .toList()
            );

            return coach;
        }).toList();
    }
}