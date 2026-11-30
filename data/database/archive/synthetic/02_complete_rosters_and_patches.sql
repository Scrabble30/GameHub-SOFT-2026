-- Complete undersized active rosters with clearly labelled fictional players.
-- Existing players and historical memberships are preserved; teams with more
-- than five members are left intact. Safe to rerun on the same database.
-- Missing patches receive an existing TEST patch, not a verified game version.
USE gameHub;
SET time_zone = '+00:00';
START TRANSACTION;
CREATE TEMPORARY TABLE tmp_roster_missing AS
SELECT t.id AS team_id, GREATEST(0, 5 - COUNT(DISTINCT CASE
  WHEN tp.joined_at <= UTC_TIMESTAMP() AND (tp.left_at IS NULL OR tp.left_at > UTC_TIMESTAMP())
  THEN tp.player_id END)) AS missing
FROM teams t LEFT JOIN team_players tp ON tp.team_id = t.id GROUP BY t.id;
CREATE TEMPORARY TABLE tmp_roster_new AS
SELECT team_id, n, CONCAT('TEST fill T', team_id, ' P', n) AS nickname
FROM tmp_roster_missing JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5) numbers ON n <= missing;
INSERT INTO players (nickname)
SELECT x.nickname FROM tmp_roster_new x WHERE NOT EXISTS (SELECT 1 FROM players p WHERE p.nickname=x.nickname);
INSERT INTO team_players (team_id, player_id, joined_at, left_at)
SELECT x.team_id,p.id,'2020-01-01 00:00:00',NULL FROM tmp_roster_new x JOIN players p ON p.nickname=x.nickname
WHERE NOT EXISTS (SELECT 1 FROM team_players tp WHERE tp.team_id=x.team_id AND tp.player_id=p.id AND tp.joined_at <= UTC_TIMESTAMP() AND (tp.left_at IS NULL OR tp.left_at > UTC_TIMESTAMP()));
UPDATE games g JOIN patches p ON p.version='TEST-001' SET g.patch_id=p.id WHERE g.patch_id IS NULL;
DROP TEMPORARY TABLE tmp_roster_new;
DROP TEMPORARY TABLE tmp_roster_missing;
COMMIT;
