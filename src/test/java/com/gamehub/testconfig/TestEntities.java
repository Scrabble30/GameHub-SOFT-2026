package com.gamehub.testconfig;

import java.time.LocalDateTime;

import com.gamehub.entity.Player;
import com.gamehub.entity.Team;
import com.gamehub.entity.Tournament;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Builds entities for integration tests. Each test persists only the entities
 * it needs, so a new fixture never forces unrelated repositories on other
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

    public static Tournament tournament(String name) {
        return new Tournament(
                name,
                LocalDateTime.of(2026, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 31, 23, 59));
    }
}
