USE gameHub;

CREATE TABLE ticket_orders (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    match_id BIGINT UNSIGNED NOT NULL,
    user_id BIGINT UNSIGNED NOT NULL,
    request_id CHAR(36) NOT NULL,
    quantity INT NOT NULL,
    total_dkk DECIMAL(10,2) NOT NULL,
    holder_name VARCHAR(150) NULL,
    holder_address VARCHAR(255) NULL,
    holder_zip VARCHAR(20) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (match_id) REFERENCES matches(id),
    FOREIGN KEY (user_id) REFERENCES app_users(id),
    UNIQUE KEY uq_purchase_request (match_id, user_id, request_id),
    CHECK (quantity > 0),
    CHECK (total_dkk >= 0)
);
