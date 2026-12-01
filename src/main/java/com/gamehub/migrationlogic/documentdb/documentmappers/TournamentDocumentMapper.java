package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;

import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.TournamentDocument;
import com.gamehub.migrationlogic.MySqlSnapshot;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.date;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.id;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.string;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.time;

@Component
public class TournamentDocumentMapper {

    public List<TournamentDocument> mapAll(MySqlSnapshot snapshot) {

        var links = snapshot.tables().get("tournament_teams");
        var venues = snapshot.tables().get("venues");

        return snapshot.tables().get("tournaments").stream().map(row -> {

            Long tournamentId = id(row, "id");
            Long venueId = id(row, "venue_id");

            var teams = links.stream()
                    .filter(link -> tournamentId.equals(id(link, "tournament_id")))
                    .map(link -> new TournamentDocument.RegisteredTeam(
                            id(link, "team_id"),
                            time(link, "registered_at")
                    ))
                    .toList();

            TournamentDocument tournament = new TournamentDocument(
                    tournamentId,
                    string(row, "name"),
                    date(row, "start_date"),
                    date(row, "end_date"),
                    time(row, "created_at"),
                    teams
            );

            tournament.setVenueId(venueId);

            // A tournament may not have a venue assigned.
            if (venueId != null) {
                venues.stream()
                        .filter(venue -> venueId.equals(id(venue, "id")))
                        .findFirst()
                        .ifPresent(venue -> tournament.setVenue(
                                new TournamentDocument.VenueSummary(
                                        venueId,
                                        string(venue, "name"),
                                        string(venue, "city"),
                                        string(venue, "country")
                                )
                        ));
            }

            return tournament;

        }).toList();
    }
}