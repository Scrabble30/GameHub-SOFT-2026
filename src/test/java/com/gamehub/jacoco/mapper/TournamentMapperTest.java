package com.gamehub.jacoco.mapper;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.gamehub.dto.TournamentResponse;
import com.gamehub.dto.VenueResponse;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.Venue;
import com.gamehub.mapper.TournamentMapper;
import com.gamehub.mapper.VenueMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TournamentMapperTest {

    @Mock
    private Tournament tournament;

    @Mock
    private Venue venue;

    @Mock
    private VenueMapper venueMapper;

    @InjectMocks
    private TournamentMapper tournamentMapper;

    /* Check that a tournament response includes the mapped venue. */
    @Test
    void includesVenueWhenTournamentHasVenue() {
        // Arrange
        VenueResponse venueResponse = new VenueResponse(1L, "Royal Arena", "Copenhagen", "Denmark", 12000);
        when(tournament.getVenue()).thenReturn(venue);
        when(venueMapper.toResponse(venue)).thenReturn(venueResponse);

        // Act
        TournamentResponse result = tournamentMapper.toResponse(tournament);

        // Assert
        assertSame(venueResponse, result.venue());
        verify(venueMapper).toResponse(venue);
    }

    /* Check that a tournament without a venue produces a null venue response. */
    @Test
    void returnsNullWhenTournamentHasNoVenue() {
        // Arrange
        when(tournament.getVenue()).thenReturn(null);

        // Act
        TournamentResponse result = tournamentMapper.toResponse(tournament);

        // Assert
        assertNull(result.venue());
        verifyNoInteractions(venueMapper);
    }
}
