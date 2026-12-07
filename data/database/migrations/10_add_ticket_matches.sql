USE gameHub;

-- Add the extra demo matches to an existing database without duplicating them.
SET @exhibition = (
    SELECT id FROM tournaments
    WHERE name = 'GameHub Exhibition' AND venue_id = 31
    ORDER BY id DESC LIMIT 1
);

INSERT INTO tournament_teams (tournament_id, team_id)
SELECT @exhibition, teams.id FROM teams
WHERE @exhibition IS NOT NULL AND teams.id IN (3, 4)
  AND NOT EXISTS (
      SELECT 1 FROM tournament_teams
      WHERE tournament_id = @exhibition AND team_id = teams.id
  );

INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, scheduled_at)
SELECT @exhibition, 3, 4, 'BO3', CURRENT_DATE + INTERVAL 32 DAY + INTERVAL 19 HOUR
WHERE @exhibition IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM matches JOIN tournaments ON tournaments.id = matches.tournament_id WHERE tournaments.name IN ('GameHub Exhibition', 'GameHub Berlin Exhibition') AND team_a_id = 3 AND team_b_id = 4);

INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, scheduled_at)
SELECT @exhibition, 1, 3, 'BO3', CURRENT_DATE + INTERVAL 34 DAY + INTERVAL 18 HOUR
WHERE @exhibition IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM matches JOIN tournaments ON tournaments.id = matches.tournament_id WHERE tournaments.name IN ('GameHub Exhibition', 'GameHub Small Arena Exhibition') AND team_a_id = 1 AND team_b_id = 3);

UPDATE tournaments
SET end_date = GREATEST(COALESCE(end_date, CURRENT_DATE), CURRENT_DATE + INTERVAL 35 DAY)
WHERE id = @exhibition;
