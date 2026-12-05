USE gameHub;

CREATE TABLE match_status_history (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    match_id BIGINT UNSIGNED NOT NULL,
    old_status VARCHAR(20) NOT NULL,
    new_status VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_match_status_history_match (match_id),
    CONSTRAINT fk_match_status_history_match
        FOREIGN KEY (match_id) REFERENCES matches(id)
) ENGINE = InnoDB;
