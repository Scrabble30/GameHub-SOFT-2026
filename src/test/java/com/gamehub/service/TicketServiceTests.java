package com.gamehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gamehub.dto.CheckoutItemRequest;
import com.gamehub.dto.CheckoutItemResponse;
import com.gamehub.dto.CheckoutRequest;
import com.gamehub.entity.Match;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.Venue;
import com.gamehub.enums.Currency;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.TicketMapper;
import com.gamehub.repository.MatchRepository;
import com.gamehub.testconfig.TestEntities;

@ExtendWith(MockitoExtension.class)
class TicketServiceTests {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 10, 0);
    private static final BigDecimal UNIT_DKK = new BigDecimal("100.00");
    private static final long MATCH_ID = 1L;

    private MockedStatic<LocalDateTime> clock;

    @Mock
    private CurrencyService currencyService;

    @Mock
    private MatchRepository matchRepository;

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        clock = mockStatic(LocalDateTime.class);
        clock.when(LocalDateTime::now).thenReturn(NOW);

        ticketService = new TicketService(currencyService, matchRepository, new TicketMapper());
    }

    @AfterEach
    void tearDown() {
        clock.close();
    }

    @Test
    @DisplayName("checkout rejects an empty cart")
    void rejectsEmptyCart() {
        // Arrange
        CheckoutRequest request = new CheckoutRequest(
                List.of(),
                "Test Holder", "Test Street 1", "2200", "DKK");

        // Act
        Throwable exception = catchThrowable(() -> ticketService.checkout(request));

        // Assert
        assertThat(exception)
                .isInstanceOf(BusinessValidationException.class)
                .hasMessage("The cart is empty.");
    }

    @Test
    @DisplayName("checkout rejects a cart with the same match twice")
    void rejectsDuplicateMatchInCart() {
        // Arrange
        CheckoutRequest request = new CheckoutRequest(
                List.of(
                        new CheckoutItemRequest(
                                MATCH_ID, 1, UUID.randomUUID(),
                                BigDecimal.ONE, null, UNIT_DKK),
                        new CheckoutItemRequest(
                                MATCH_ID, 2, UUID.randomUUID(),
                                BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        // Act
        Throwable exception = catchThrowable(() -> ticketService.checkout(request));

        // Assert
        assertThat(exception)
                .isInstanceOf(BusinessValidationException.class)
                .hasMessage("Each match can only appear once in the cart.");
    }

    // TC-QTY-03, TC-QTY-04, TC-QTY-05, TC-QTY-06
    @ParameterizedTest(name = "accepts quantity = {0}")
    @DisplayName("checkout accepts quantities from one to four")
    @ValueSource(ints = { 1, 2, 3, 4 })
    void acceptsQuantitiesOneToFour(int quantity) {
        // Arrange
        Venue venue = TestEntities.venue(10);
        Tournament tournament = TestEntities.tournament("Test Tournament", venue);
        Match match = TestEntities.match(tournament, MatchStatus.SCHEDULED, NOW.plusHours(1));

        BigDecimal totalDkk = UNIT_DKK.multiply(BigDecimal.valueOf(quantity));
        CurrencyService.Quote quote = new CurrencyService.Quote(
                Currency.DKK, // currency
                "1", // rate
                null, // rateDate
                false, // cached
                UNIT_DKK.toPlainString(), // unitDkk
                quantity, // quantity
                UNIT_DKK.toPlainString(), // unitAmount
                totalDkk.toPlainString(), // totalDkk
                totalDkk.toPlainString()); // totalAmount

        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutItemRequest(
                        MATCH_ID, quantity, UUID.randomUUID(),
                        BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.of(match));
        when(currencyService.quote(Currency.DKK, quantity)).thenReturn(quote);

        // Act
        List<CheckoutItemResponse> checkoutItems = ticketService.checkout(request);

        // Assert
        assertEquals(1, checkoutItems.size());

        CheckoutItemResponse checkoutItem = checkoutItems.getFirst();

        assertEquals(quantity, checkoutItem.quantity());
        assertEquals(0, totalDkk.compareTo(checkoutItem.totalDkk()));
    }

    // TC-QTY-01, TC-QTY-02, TC-QTY-07
    @ParameterizedTest(name = "rejects quantity = {0}")
    @DisplayName("checkout rejects quantities outside one to four")
    @ValueSource(ints = { -1, 0, 5 })
    void rejectsQuantitiesOutsideOneToFour(int quantity) {
        // Arrange
        Venue venue = TestEntities.venue(10);
        Tournament tournament = TestEntities.tournament("Test Tournament", venue);
        Match match = TestEntities.match(tournament, MatchStatus.SCHEDULED, NOW.plusHours(1));

        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutItemRequest(
                        MATCH_ID, quantity, UUID.randomUUID(),
                        BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.of(match));

        // Act
        Throwable exception = catchThrowable(() -> ticketService.checkout(request));

        // Assert
        assertThat(exception)
                .isInstanceOf(BusinessValidationException.class)
                .hasMessage("Choose between 1 and 4 tickets.");
    }

    // TC-QTY-08
    @Test
    @DisplayName("checkout accepts a quantity equal to the available tickets")
    void acceptsQuantityEqualToAvailableTickets() {
        // Arrange
        Venue venue = TestEntities.venue(2);
        Tournament tournament = TestEntities.tournament("Test Tournament", venue);
        Match match = TestEntities.match(tournament, MatchStatus.SCHEDULED, NOW.plusHours(1));

        int quantity = 2;
        BigDecimal totalDkk = UNIT_DKK.multiply(BigDecimal.valueOf(quantity));
        CurrencyService.Quote quote = new CurrencyService.Quote(
                Currency.DKK, // currency
                "1", // rate
                null, // rateDate
                false, // cached
                UNIT_DKK.toPlainString(), // unitDkk
                quantity, // quantity
                UNIT_DKK.toPlainString(), // unitAmount
                totalDkk.toPlainString(), // totalDkk
                totalDkk.toPlainString()); // totalAmount

        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutItemRequest(
                        MATCH_ID, quantity, UUID.randomUUID(),
                        BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.of(match));
        when(currencyService.quote(Currency.DKK, quantity)).thenReturn(quote);

        // Act
        List<CheckoutItemResponse> checkoutItems = ticketService.checkout(request);

        // Assert
        assertEquals(1, checkoutItems.size());
        assertEquals(quantity, checkoutItems.getFirst().quantity());
    }

    // TC-QTY-09
    @Test
    @DisplayName("checkout rejects a quantity above the available tickets")
    void rejectsQuantityAboveAvailableTickets() {
        // Arrange
        Venue venue = TestEntities.venue(2);
        Tournament tournament = TestEntities.tournament("Test Tournament", venue);
        Match match = TestEntities.match(tournament, MatchStatus.SCHEDULED, NOW.plusHours(1));

        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutItemRequest(
                        MATCH_ID, 3, UUID.randomUUID(),
                        BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.of(match));

        // Act
        Throwable exception = catchThrowable(() -> ticketService.checkout(request));

        // Assert
        assertThat(exception)
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage("Not enough seats left.");
    }

    @Test
    @DisplayName("checkout rejects a match that does not exist")
    void rejectsUnknownMatch() {
        // Arrange
        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutItemRequest(
                        MATCH_ID, 1, UUID.randomUUID(),
                        BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.empty());

        // Act
        Throwable exception = catchThrowable(() -> ticketService.checkout(request));

        // Assert
        assertThat(exception)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found.");
    }

    // TC-MATCH-02, TC-MATCH-03, TC-MATCH-04
    @ParameterizedTest(name = "rejects ineligible match: {0}")
    @DisplayName("checkout rejects ineligible matches")
    @MethodSource("ineligibleMatchesProvider")
    void rejectsIneligibleMatch(Match match) {
        // Arrange
        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutItemRequest(
                        MATCH_ID, 1, UUID.randomUUID(),
                        BigDecimal.ONE, null, UNIT_DKK)),
                "Test Holder", "Test Street 1", "2200", "DKK");

        when(matchRepository.findById(MATCH_ID)).thenReturn(Optional.of(match));

        // Act
        Throwable exception = catchThrowable(() -> ticketService.checkout(request));

        // Assert
        assertThat(exception)
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage("Tickets are unavailable for this match.");
    }

    private static Stream<Named<Match>> ineligibleMatchesProvider() {
        Venue venue = TestEntities.venue(100);
        Venue noCapacityVenue = TestEntities.venue(null);
        Tournament tournament = TestEntities.tournament("Test Cup", venue);
        Tournament noCapTournament = TestEntities.tournament("Test Cup", noCapacityVenue);

        return Stream.of(
                Named.of(
                        "match starting now", // TC-MATCH-02 (today)
                        TestEntities.match(tournament, MatchStatus.SCHEDULED, NOW)),
                Named.of(
                        "match in the past", // TC-MATCH-03 (past)
                        TestEntities.match(tournament, MatchStatus.SCHEDULED, NOW.minusDays(1))),
                Named.of(
                        "match without venue capacity", // TC-MATCH-04 (no capacity)
                        TestEntities.match(noCapTournament, MatchStatus.SCHEDULED, NOW.plusDays(1))));
    }
}
