package com.gamehub.jacoco.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.math.BigDecimal;
import java.util.stream.Stream;

import com.gamehub.service.WinRate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WinRateTest {
    /* Check win percentages for different valid match results,
       including rounding and the cases with zero or all wins. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("validResults")
    void calculatesWinPercentage(String scenario, long wins, long played, BigDecimal expected) {
        // Arrange
        WinRate winRate = new WinRate(wins, played);

        // Act
        BigDecimal result = winRate.percentage();

        // Assert
        assertEquals(expected, result);
    }

    /* Check that the win percentage is null when no matches have been played. */
    @Test
    void noMatchesHasNoPercentage() {
        // Arrange
        WinRate winRate = new WinRate(0, 0);

        // Act
        BigDecimal result = winRate.percentage();

        // Assert
        assertNull(result);
    }

    /* Check that negative numbers and more wins than matches are rejected. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidResults")
    void rejectsImpossibleResults(String scenario, long wins, long played) {
        // Arrange
        // JUnit supplies the invalid wins and played values.

        // Act
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new WinRate(wins, played));

        // Assert
        assertEquals("Wins must be between 0 and matches played.", error.getMessage());
    }

    static Stream<Arguments> validResults() {
        return Stream.of(
                arguments("no wins", 0, 4, new BigDecimal("0.00")),
                arguments("one win out of three, rounded", 1, 3, new BigDecimal("33.33")),
                arguments("two wins out of three, rounded", 2, 3, new BigDecimal("66.67")),
                arguments("all matches won", 4, 4, new BigDecimal("100.00")));
    }

    static Stream<Arguments> invalidResults() {
        return Stream.of(
                arguments("negative wins", -1, 2),
                arguments("negative matches", 0, -1),
                arguments("more wins than matches", 3, 2));
    }
}
