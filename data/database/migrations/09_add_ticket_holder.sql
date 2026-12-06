-- Run once on an existing gameHub database before starting the updated backend.
USE gameHub;
ALTER TABLE ticket_orders
    ADD COLUMN holder_name VARCHAR(150) NULL,
    ADD COLUMN holder_address VARCHAR(255) NULL,
    ADD COLUMN holder_zip VARCHAR(20) NULL;
