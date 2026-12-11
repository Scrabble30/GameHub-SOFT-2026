-- Local demo accounts for Postman. Both passwords are 12345678, hashed with BCrypt.
-- These credentials are public and must not be used in a production database.
USE gameHub;

INSERT INTO app_users (email, password_hash, role)
VALUES
    ('admin@gmail.com', '$2a$10$3Q6auRPHmIrkT34rV.bDX.8WTBOGOvj8dxaJm6nfw0ko1zykpMcQq', 'ADMIN'),
    ('user@gmail.com', '$2a$10$ud3tsKDqDJ/.52AWOP/5k.jD.jkuZ6CYF4gibTb63ZgTDAHdjxYSi', 'USER');
