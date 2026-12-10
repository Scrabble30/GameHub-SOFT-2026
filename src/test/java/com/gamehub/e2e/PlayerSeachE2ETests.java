
package com.gamehub.e2e;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import com.gamehub.entity.Player;
import com.gamehub.repository.PlayerRepository;
import com.gamehub.testconfig.MySqlTestConfiguration;
import com.gamehub.testconfig.TestEntities;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(MySqlTestConfiguration.class)
class PlayerSearchE2ETests {

    private static final String BASE_URL = "http://localhost:";

    @LocalServerPort
    private int port;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Playwright playwright;
    private Browser browser;
    private Page page;

    private Player player;

    @BeforeEach
    void setUp() {

        // Arrange
        player = playerRepository.saveAndFlush(
                TestEntities.player("Playwright-" + UUID.randomUUID()));

        jdbcTemplate.update(
                """
                INSERT INTO player_statistics
                (player_id, games_played, wins, losses, win_rate)
                VALUES (?, ?, ?, ?, ?)
                """,
                player.getId(),
                20,
                12,
                8,
                new BigDecimal("60.00"));

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(true));
        
        page = browser.newPage();

        page.navigate(BASE_URL + port + "/");
    }

    @AfterEach
    void tearDown() {

        if (page != null) {
            page.close();
        }

        if (browser != null) {
            browser.close();
        }

        if (playwright != null) {
            playwright.close();
        }

        if (player != null) {
            jdbcTemplate.update(
                    "DELETE FROM player_statistics WHERE player_id = ?",
                    player.getId());

            playerRepository.deleteById(player.getId());
        }
    }

@Test
@DisplayName("TC-PS-06 - Empty player search is rejected")
void emptyPlayerSearchIsRejected() {

    // Arrange
    Locator playerName = page.locator("#player-name");
    Locator searchButton = page.locator("#player-form button[type='submit']");

    playerName.fill("");

    // Act
    searchButton.click();

    // Assert
    assertAll(
            () -> assertThat(playerName).hasValue(""),
            () -> assertThat(page.locator("#player-name:invalid"))
                    .hasCount(1)
    );
}

    @Test
    @DisplayName("TC-PS-08: Player statistics are displayed on the search page")
    void playerStatisticsAreDisplayedOnSearchPage() {

        // Arrange
        page.locator("#player-name").fill(player.getNickname());

        // Act
        page.locator("#player-form button[type='submit']").click();

        // Assert
        assertAll(
                () -> assertEquals(BASE_URL + port + "/", page.url()),
                () -> assertThat(page.locator("#result")).isVisible(),
                () -> assertThat(page.locator("#handle"))
                        .hasText(player.getNickname()),
                () -> assertThat(page.locator("#games"))
                        .hasText("20")
        );
    }

    @Test
    @DisplayName("TC-PS-09: Visitor can search for a player")
    void visitorCanSearchForPlayer() {

        // Arrange
        page.locator("#player-name").fill(player.getNickname());

        // Act
        page.locator("#player-form button[type='submit']").click();

        // Assert
        assertAll(
                () -> assertThat(page.locator("[data-user]"))
                        .hasText("Guest"),
                () -> assertThat(page.locator("#result")).isVisible(),
                () -> assertThat(page.locator("#handle"))
                        .hasText(player.getNickname()),
                () -> assertThat(page.locator("#games"))
                        .hasText("20"),
                () -> assertThat(page.locator("#wins"))
                        .hasText("12"),
                () -> assertThat(page.locator("#losses"))
                        .hasText("8"),
                () -> assertThat(page.locator("#rate"))
                        .hasText("60%")
        );
    }
}
