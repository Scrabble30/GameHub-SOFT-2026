package com.gamehub.migrationlogic;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.gamehub.migrationlogic.documentdb.MongoMigrationService;
import com.gamehub.migrationlogic.documentdb.documentmappers.*;
import com.gamehub.repository.document.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class MongoMigrationFailureTests {

    @Test
    void failureStopsLaterCollectionsAfterEarlierWrites() {

        var players = mock(PlayerDocumentRepository.class);
        var teams = mock(TeamDocumentRepository.class);
        var champions = mock(ChampionDocumentRepository.class);

        var playerMapper = mock(PlayerDocumentMapper.class);
        var teamMapper = mock(TeamDocumentMapper.class);

        when(playerMapper.mapAll(any())).thenReturn(List.of());
        when(teamMapper.mapAll(any())).thenReturn(List.of());

        when(teams.saveAll(any()))
                .thenThrow(new IllegalStateException("write failed"));

        var service = new MongoMigrationService(
                players,
                teams,
                champions,
                mock(TournamentDocumentRepository.class),
                mock(MatchDocumentRepository.class),
                mock(UserDocumentRepository.class),

                mock(CoachDocumentRepository.class),
                mock(VenueDocumentRepository.class),
                mock(PatchDocumentRepository.class),
                mock(ItemDocumentRepository.class),
                mock(PlayerAiAnalysisDocumentRepository.class),

                playerMapper,
                teamMapper,
                mock(ChampionDocumentMapper.class),
                mock(TournamentDocumentMapper.class),
                mock(MatchDocumentMapper.class),
                mock(UserDocumentMapper.class),

                mock(CoachDocumentMapper.class),
                mock(VenueDocumentMapper.class),
                mock(PatchDocumentMapper.class),
                mock(ItemDocumentMapper.class),
                mock(PlayerAiAnalysisDocumentMapper.class)
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.migrate(new MySqlSnapshot(Map.of()))
        );

        verify(players).saveAll(any());
        verify(teams).saveAll(any());

        // Migration should stop when saving teams fails.
        verifyNoInteractions(champions);
    }
}