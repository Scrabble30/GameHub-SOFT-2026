-- ============================================================
-- GameHub: League of Legends Esports
-- Requires MySQL 8.0.16 or newer.
--
-- Run once to create a NEW database.
-- This script does not migrate an existing database.
--
-- Assumptions:
--   - Matches use BO1, BO3 or BO5.
--   - Games have no draws.
--   - Match winners are determined by game wins.
--   - Walkovers and forfeits are not included.
--   - Game rows are created when their results are recorded.
-- ============================================================

CREATE DATABASE IF NOT EXISTS gameHub
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE gameHub;


-- ============================================================
-- 1. TABLES
-- ============================================================

CREATE TABLE app_users (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_app_users_email (email)
) ENGINE = InnoDB;


CREATE TABLE players (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nickname VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    UNIQUE KEY uq_player_nickname (nickname)
) ENGINE = InnoDB;


CREATE TABLE teams (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(20) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    UNIQUE KEY uq_team_name (name)
) ENGINE = InnoDB;


-- Coaches can have multiple separate membership periods with a team.
CREATE TABLE coaches (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    nickname VARCHAR(100) NULL,
    nationality VARCHAR(100) NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE team_coaches (
    team_id BIGINT UNSIGNED NOT NULL,
    coach_id BIGINT UNSIGNED NOT NULL,
    joined_at DATETIME NOT NULL,
    left_at DATETIME NULL,
    PRIMARY KEY (team_id, coach_id, joined_at),
    INDEX idx_team_coaches_coach_joined (coach_id, joined_at),
    CONSTRAINT fk_team_coaches_team FOREIGN KEY (team_id) REFERENCES teams (id),
    CONSTRAINT fk_team_coaches_coach FOREIGN KEY (coach_id) REFERENCES coaches (id),
    CONSTRAINT chk_coach_membership_dates CHECK (left_at IS NULL OR left_at > joined_at)
) ENGINE = InnoDB;

CREATE TABLE team_players (
    team_id BIGINT UNSIGNED NOT NULL,
    player_id BIGINT UNSIGNED NOT NULL,
    joined_at DATETIME NOT NULL,
    left_at DATETIME NULL,

    -- A player can return to the same team at a later date.
    PRIMARY KEY (team_id, player_id, joined_at),

    -- Useful for retrieving a player's membership history.
    INDEX idx_team_players_player_joined (player_id, joined_at),

    CONSTRAINT fk_team_players_team
        FOREIGN KEY (team_id) REFERENCES teams (id),

    CONSTRAINT fk_team_players_player
        FOREIGN KEY (player_id) REFERENCES players (id),

    CONSTRAINT chk_membership_dates
        CHECK (left_at IS NULL OR left_at > joined_at)
) ENGINE = InnoDB;


CREATE TABLE champions (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,

    -- Enter the actual release date.
    released_at DATE NOT NULL,

    PRIMARY KEY (id),

    UNIQUE KEY uq_champion_name (name)
) ENGINE = InnoDB;


CREATE TABLE champion_roles (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(45) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uq_champion_role_name (name)
) ENGINE = InnoDB;


CREATE TABLE champions_has_champion_roles (
    champions_id BIGINT UNSIGNED NOT NULL,
    champion_roles_id INT NOT NULL,

    PRIMARY KEY (champions_id, champion_roles_id),

    CONSTRAINT fk_champion_role_champion
        FOREIGN KEY (champions_id) REFERENCES champions (id),

    CONSTRAINT fk_champion_role_role
        FOREIGN KEY (champion_roles_id) REFERENCES champion_roles (id)
) ENGINE = InnoDB;


CREATE TABLE venues (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    capacity INT UNSIGNED NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE patches (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    version VARCHAR(32) NOT NULL,
    release_date DATE NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_patches_version (version)
) ENGINE = InnoDB;

-- Item attributes describe one chosen dataset version, not patch history.
CREATE TABLE items (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    -- ID assigned by the external item data source (for example, Riot).
    external_item_id INT UNSIGNED NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT NULL,
    gold_cost INT UNSIGNED NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_items_external_item_id (external_item_id)
) ENGINE = InnoDB;

CREATE TABLE tournaments (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    venue_id BIGINT UNSIGNED NULL,
    name VARCHAR(200) NOT NULL,
    start_date DATETIME NULL,
    end_date DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    CONSTRAINT fk_tournaments_venue
        FOREIGN KEY (venue_id) REFERENCES venues (id),

    CONSTRAINT chk_tournament_dates
        CHECK (
            end_date IS NULL
            OR (
                start_date IS NOT NULL
                AND end_date >= start_date
            )
        )
) ENGINE = InnoDB;


CREATE TABLE tournament_teams (
    tournament_id BIGINT UNSIGNED NOT NULL,
    team_id BIGINT UNSIGNED NOT NULL,
    registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (tournament_id, team_id),

    CONSTRAINT fk_tournament_teams_tournament
        FOREIGN KEY (tournament_id) REFERENCES tournaments (id),

    CONSTRAINT fk_tournament_teams_team
        FOREIGN KEY (team_id) REFERENCES teams (id)
) ENGINE = InnoDB;


CREATE TABLE matches (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    tournament_id BIGINT UNSIGNED NOT NULL,
    team_a_id BIGINT UNSIGNED NOT NULL,
    team_b_id BIGINT UNSIGNED NOT NULL,

    format ENUM('BO1', 'BO3', 'BO5') NOT NULL,

    status ENUM(
        'SCHEDULED',
        'IN_PROGRESS',
        'COMPLETED',
        'CANCELLED'
    ) NOT NULL DEFAULT 'SCHEDULED',

    winner_team_id BIGINT UNSIGNED NULL,
    scheduled_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    -- Useful for tournament queries filtering by status.
    INDEX idx_matches_tournament_status (tournament_id, status),

    -- Useful for finding matches involving a team.
    INDEX idx_matches_team_a (team_a_id),
    INDEX idx_matches_team_b (team_b_id),

    CONSTRAINT fk_matches_tournament
        FOREIGN KEY (tournament_id) REFERENCES tournaments (id),

    -- Both participants must be registered for this tournament.
    CONSTRAINT fk_matches_registered_team_a
        FOREIGN KEY (tournament_id, team_a_id)
        REFERENCES tournament_teams (tournament_id, team_id),

    CONSTRAINT fk_matches_registered_team_b
        FOREIGN KEY (tournament_id, team_b_id)
        REFERENCES tournament_teams (tournament_id, team_id),

    CONSTRAINT fk_matches_winner
        FOREIGN KEY (winner_team_id) REFERENCES teams (id),

    CONSTRAINT chk_different_match_teams
        CHECK (team_a_id <> team_b_id),

    CONSTRAINT chk_match_winner_participates
        CHECK (
            winner_team_id IS NULL
            OR winner_team_id IN (team_a_id, team_b_id)
        ),

    CONSTRAINT chk_match_completion
        CHECK (
            (
                status = 'COMPLETED'
                AND winner_team_id IS NOT NULL
            )
            OR (
                status <> 'COMPLETED'
                AND winner_team_id IS NULL
            )
        )
) ENGINE = InnoDB;


CREATE TABLE games (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    patch_id BIGINT UNSIGNED NULL,
    match_id BIGINT UNSIGNED NOT NULL,
    game_number INT UNSIGNED NOT NULL,
    winner_team_id BIGINT UNSIGNED NULL,
    started_at DATETIME NULL,
    ended_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    UNIQUE KEY uq_game_number_per_match (match_id, game_number),

    CONSTRAINT fk_games_patch
        FOREIGN KEY (patch_id) REFERENCES patches (id),

    CONSTRAINT fk_games_match
        FOREIGN KEY (match_id) REFERENCES matches (id),

    CONSTRAINT fk_games_winner
        FOREIGN KEY (winner_team_id) REFERENCES teams (id),

    CONSTRAINT chk_positive_game_number
        CHECK (game_number > 0),

    CONSTRAINT chk_game_dates
        CHECK (
            ended_at IS NULL
            OR (
                started_at IS NOT NULL
                AND ended_at >= started_at
            )
        ),

    CONSTRAINT chk_game_completion
        CHECK (
            (
                winner_team_id IS NULL
                AND ended_at IS NULL
            )
            OR (
                winner_team_id IS NOT NULL
                AND ended_at IS NOT NULL
            )
        )
) ENGINE = InnoDB;


CREATE TABLE player_game_stats (
    game_id BIGINT UNSIGNED NOT NULL,
    player_id BIGINT UNSIGNED NOT NULL,
    team_id BIGINT UNSIGNED NOT NULL,
    champion_id BIGINT UNSIGNED NOT NULL,

    kills INT UNSIGNED NOT NULL DEFAULT 0,
    deaths INT UNSIGNED NOT NULL DEFAULT 0,
    assists INT UNSIGNED NOT NULL DEFAULT 0,

    PRIMARY KEY (game_id, player_id),

    -- Useful for player statistics queries.
    INDEX idx_stats_player (player_id),

    -- Useful for team statistics queries.
    INDEX idx_stats_team (team_id),

    -- Useful for champion-specific statistics queries.
    INDEX idx_stats_champion (champion_id),

    CONSTRAINT fk_stats_game
        FOREIGN KEY (game_id) REFERENCES games (id),

    CONSTRAINT fk_stats_player
        FOREIGN KEY (player_id) REFERENCES players (id),

    CONSTRAINT fk_stats_team
        FOREIGN KEY (team_id) REFERENCES teams (id),

    CONSTRAINT fk_stats_champion
        FOREIGN KEY (champion_id) REFERENCES champions (id)
) ENGINE = InnoDB;


-- End-of-game build; up to six item slots per player and game.
CREATE TABLE player_game_items (
    game_id BIGINT UNSIGNED NOT NULL,
    player_id BIGINT UNSIGNED NOT NULL,
    item_slot TINYINT UNSIGNED NOT NULL,
    item_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (game_id, player_id, item_slot),
    INDEX idx_player_game_items_item (item_id),
    CONSTRAINT fk_player_game_items_stats
        FOREIGN KEY (game_id, player_id) REFERENCES player_game_stats (game_id, player_id),
    CONSTRAINT fk_player_game_items_item FOREIGN KEY (item_id) REFERENCES items (id),
    CONSTRAINT chk_player_game_item_slot CHECK (item_slot BETWEEN 1 AND 6)
) ENGINE = InnoDB;
