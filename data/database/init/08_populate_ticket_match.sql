USE gameHub;

-- Three upcoming matches for the ticket page on a fresh install.
INSERT INTO tournaments (venue_id, name, start_date, end_date)
VALUES (31, 'GameHub Exhibition', CURRENT_DATE + INTERVAL 30 DAY, CURRENT_DATE + INTERVAL 35 DAY);
SET @exhibition = LAST_INSERT_ID();
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@exhibition, 1), (@exhibition, 2), (@exhibition, 3), (@exhibition, 4);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, scheduled_at)
VALUES (@exhibition, 1, 2, 'BO3', CURRENT_DATE + INTERVAL 30 DAY + INTERVAL 18 HOUR),
       (@exhibition, 3, 4, 'BO3', CURRENT_DATE + INTERVAL 32 DAY + INTERVAL 19 HOUR),
       (@exhibition, 1, 3, 'BO3', CURRENT_DATE + INTERVAL 34 DAY + INTERVAL 18 HOUR);
