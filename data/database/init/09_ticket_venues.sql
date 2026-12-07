USE gameHub;

-- A small fictional arena makes the low-availability example clear without fake orders.
INSERT INTO venues (name, city, country, capacity)
SELECT 'GameHub Demo Arena', 'Copenhagen', 'Denmark', 8
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = 'GameHub Demo Arena');
SET @small_venue = (SELECT id FROM venues WHERE name = 'GameHub Demo Arena' ORDER BY id LIMIT 1);
SET @exhibition = (SELECT id FROM tournaments WHERE name = 'GameHub Exhibition' AND venue_id = 31 ORDER BY id DESC LIMIT 1);

INSERT INTO tournaments (venue_id, name, start_date, end_date)
SELECT 33, 'GameHub Berlin Exhibition', start_date, end_date FROM tournaments
WHERE id = @exhibition
  AND NOT EXISTS (SELECT 1 FROM tournaments WHERE name = 'GameHub Berlin Exhibition');
INSERT INTO tournaments (venue_id, name, start_date, end_date)
SELECT @small_venue, 'GameHub Small Arena Exhibition', start_date, end_date FROM tournaments
WHERE id = @exhibition
  AND NOT EXISTS (SELECT 1 FROM tournaments WHERE name = 'GameHub Small Arena Exhibition');

SET @berlin = (SELECT id FROM tournaments WHERE name = 'GameHub Berlin Exhibition' ORDER BY id LIMIT 1);
SET @small = (SELECT id FROM tournaments WHERE name = 'GameHub Small Arena Exhibition' ORDER BY id LIMIT 1);

INSERT INTO tournament_teams (tournament_id, team_id)
SELECT @berlin, id FROM teams WHERE id IN (3, 4) AND @berlin IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tournament_teams WHERE tournament_id = @berlin AND team_id = teams.id);
INSERT INTO tournament_teams (tournament_id, team_id)
SELECT @small, id FROM teams WHERE id IN (1, 3) AND @small IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tournament_teams WHERE tournament_id = @small AND team_id = teams.id);

UPDATE matches SET tournament_id = @berlin
WHERE tournament_id = @exhibition AND team_a_id = 3 AND team_b_id = 4 AND @berlin IS NOT NULL;
UPDATE matches SET tournament_id = @small
WHERE tournament_id = @exhibition AND team_a_id = 1 AND team_b_id = 3 AND @small IS NOT NULL;
