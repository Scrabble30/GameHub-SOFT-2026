package com.gamehub.e2e;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.TournamentTeam;
import com.gamehub.entity.Venue;
import com.gamehub.enums.MatchStatus;
import com.gamehub.repository.AppUserRepository;
import com.gamehub.repository.MatchRepository;
import com.gamehub.repository.TeamRepository;
import com.gamehub.repository.TournamentRepository;
import com.gamehub.repository.TournamentTeamRepository;
import com.gamehub.repository.VenueRepository;
import com.gamehub.service.CurrencyService;
import com.gamehub.testconfig.FixedClockTestConfiguration;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({ MySqlTestConfiguration.class, FixedClockTestConfiguration.class })
class TicketE2ETests {

    private static final LocalDateTime MATCH_START = LocalDateTime.of(2026, 1, 15, 19, 30);
    private static final String BASE_URL = "http://localhost:";
    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "Password123";
    private static final String HOLDER_NAME = "Frank Nielsen";
    private static final String HOLDER_ADDRESS = "Vesterbrogade 1";
    private static final String HOLDER_ZIP = "1620";

    @LocalServerPort
    private int port;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TournamentTeamRepository tournamentTeamRepository;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private CurrencyService currencyService;

    static Playwright playwright;
    static Browser browser;

    private Page page;

    @BeforeAll
    static void beforeAll() {
        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(true));
    }

    @BeforeEach
    void setUp() {
        Venue venue = venueRepository.saveAndFlush(
                TestEntities.venue(50));

        Tournament tournament = tournamentRepository.saveAndFlush(
                TestEntities.tournament("Nordic Rift Championship", venue));

        Team teamA = teamRepository.saveAndFlush(
                TestEntities.team("Copenhagen Crusaders", "CPH"));
        Team teamB = teamRepository.saveAndFlush(
                TestEntities.team("Aarhus Aces", "AAR"));

        tournamentTeamRepository.saveAllAndFlush(List.of(
                new TournamentTeam(tournament, teamA, MATCH_START.minusDays(10)),
                new TournamentTeam(tournament, teamB, MATCH_START.minusDays(8))));

        matchRepository.saveAndFlush(
                TestEntities.match(
                        tournament,
                        teamA,
                        teamB,
                        MatchStatus.SCHEDULED,
                        MATCH_START));

        page = browser.newPage();
    }

    @AfterEach
    void tearDown() {
        if (page != null) {
            page.close();
        }

        matchRepository.deleteAll();
        tournamentTeamRepository.deleteAll();
        teamRepository.deleteAll();
        tournamentRepository.deleteAll();
        venueRepository.deleteAll();
        appUserRepository.deleteAll();
    }

    @AfterAll
    static void afterAll() {
        browser.close();
        playwright.close();
    }

    @Test
    @DisplayName(" TC-MATCH-05: A visitor can register, buy four tickets, and receive a receipt")
    void visitorCanBuyTicketsAndReceiveReceipt() {
        // Step 1: register a new account (this also signs the user in).
        page.navigate(BASE_URL + port + "/login.html");
        page.click("#register-tab");
        page.fill("#auth-email", EMAIL);
        page.fill("#auth-password", PASSWORD);
        page.click("#auth-submit");
        page.waitForSelector("#auth-signed-in");

        assertEquals("Account created.", page.textContent("#auth-status"));
        assertEquals(EMAIL, page.textContent("#auth-user"));

        // Step 2: open the match list from the nav bar.
        page.click("a[href='/tickets.html']");
        page.waitForSelector("#matches article.match-card");

        assertEquals("Copenhagen Crusaders",
                page.textContent("#matches article.match-card .team-a"));
        assertEquals("Aarhus Aces",
                page.textContent("#matches article.match-card .team-b"));

        // Step 3: open the ticket dialog for that match and pick four tickets.
        page.click("#matches article.match-card button");
        page.waitForSelector("#ticket-dialog[open]");

        // teams names 
        assertEquals("Copenhagen Crusaders vs Aarhus Aces",
                page.textContent("#dialog-match"));

        // buying 4 tickets
        page.click("#increase");
        page.click("#increase");
        page.click("#increase");

        assertEquals("4", page.textContent("#dialog-quantity"));

        // Step 4: add them to the cart and land on the cart page.
        page.click("#add-cart");
        page.waitForURL("**/cart.html");
        page.waitForSelector("#cart-content");

        // Verify the unit price, line total, and cart total from ticket.price-dkk.
        assertEquals("4", page.textContent("#summary-count"));
        assertEquals(expectedAmount(1), minorUnits(page.textContent("#cart-items .unit-price")));
        assertEquals(expectedAmount(4), minorUnits(page.textContent("#cart-items .line-total")));
        assertEquals(expectedAmount(4), minorUnits(page.textContent("#summary-total")));

        // Step 5: start checkout and fill in the holder details.
        page.click("#checkout-button");
        page.waitForSelector("#checkout-content");

        page.fill("#holder-name", HOLDER_NAME);
        page.fill("#holder-address", HOLDER_ADDRESS);
        page.fill("#holder-zip", HOLDER_ZIP);
        page.click("#complete");

        page.waitForSelector("#confirmation");

        // Step 6: the receipt repeats the match, quantity, total, and holder.
        assertEquals("Demo purchase complete. No payment was made.",
                page.textContent("#receipt-number"));
        assertEquals(HOLDER_NAME + " · " + HOLDER_ADDRESS + " · " + HOLDER_ZIP,
                page.textContent("#receipt-address"));

        String receiptMatch = page.textContent("#receipt-match");

        assertTrue(receiptMatch.contains("Copenhagen Crusaders vs Aarhus Aces"));
        assertTrue(receiptMatch.contains("4 ticket(s)"));
        assertEquals(expectedAmount(4), minorUnits(page.textContent("#receipt-total")));
    }

    // The browser formats currency per locale, so compare the numeric value
    // (in minor units) instead of the displayed string.
    private static long minorUnits(String formattedAmount) {
        return Long.parseLong(formattedAmount.replaceAll("[^0-9]", ""));
    }

    // Expected amount in minor units, based on the configured ticket.price-dkk.
    private long expectedAmount(int quantity) {
        return currencyService.unitDkk().movePointRight(2).longValueExact() * quantity;
    }
}
