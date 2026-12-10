package com.gamehub.testconfig;

import java.time.LocalDateTime;

import com.gamehub.entity.Match;
import com.gamehub.entity.Player;
import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;
import com.gamehub.entity.Venue;
import com.gamehub.enums.MatchFormat;
import com.gamehub.enums.MatchStatus;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Builds entity graphs for tests. Each test creates only the entities it
 * needs, so a fixture never forces unrelated repositories or setup on other
 * tests.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TestEntities {

    public static Player player(String nickname) {
        return Player.builder().nickname(nickname).build();
    }

    public static Team team(String name, String shortName) {
        return new Team(name, shortName);
    }

    public static Venue venue(Integer capacity) {
        return new Venue("Test Arena", "London", "England", capacity);
    }

    public static Tournament tournament(String name) {
        return new Tournament(
                name,
                LocalDateTime.of(2026, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 31, 23, 59));
    }

    public static Tournament tournament(String name, Venue venue) {
        Tournament tournament = tournament(name);
        tournament.setVenue(venue);
        return tournament;
    }

    public static Match match(Tournament tournament, MatchStatus status, LocalDateTime scheduledAt) {
        return match(
                tournament,
                team("Team Alpha", "ALP"),
                team("Team Beta", "BET"),
                status,
                scheduledAt);
    }

    public static Match match(Tournament tournament, Team teamA, Team teamB, MatchStatus status,
            LocalDateTime scheduledAt) {
        return new Match(
                tournament,
                teamA,
                teamB,
                MatchFormat.BO3,
                status,
                scheduledAt);
    }
}
