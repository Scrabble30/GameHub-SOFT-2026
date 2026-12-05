USE gameHub;

-- Stores the latest aggregate statistics for every player.
CREATE TABLE player_statistics (
    player_id BIGINT UNSIGNED NOT NULL,
    games_played INT UNSIGNED NOT NULL DEFAULT 0,
    wins INT UNSIGNED NOT NULL DEFAULT 0,
    losses INT UNSIGNED NOT NULL DEFAULT 0,
    win_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (player_id),
    CONSTRAINT fk_player_statistics_player
        FOREIGN KEY (player_id) REFERENCES players(id)
) ENGINE = InnoDB;
