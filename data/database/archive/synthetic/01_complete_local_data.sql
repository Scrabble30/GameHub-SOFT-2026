-- GameHub: synthetic completion of existing local MySQL data.
-- Run after the base seed and any Cito imports; this file does not alter the schema.
-- Fictional memberships for previously unassigned players do NOT describe real careers.
-- TEST-prefixed players, coaches, venues, patches, items, dates, games, statistics,
-- and item builds are synthetic. Generated links to real matches are not real results.
-- The first 10 eligible completed matches with no games are used on the FIRST run.
-- Do not rerun: the selection would advance to other matches and generate more data.
-- Back up the local database before running. MySQL client aborts on error;
-- the transaction then rolls back when the connection closes.
USE gameHub;
SET time_zone = '+00:00';
CREATE TEMPORARY TABLE tmp_test_numbers (n INT PRIMARY KEY);
INSERT INTO tmp_test_numbers (n)
SELECT a.n + 10*b.n FROM
(SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
CROSS JOIN
(SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b;

CREATE TEMPORARY TABLE tmp_test_matches AS
SELECT m.id,m.team_a_id,m.team_b_id,m.winner_team_id,m.format,m.scheduled_at
FROM matches m WHERE m.status='COMPLETED' AND m.scheduled_at IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM games g WHERE g.match_id=m.id)
ORDER BY m.id LIMIT 10;
CREATE TEMPORARY TABLE tmp_test_teams (id BIGINT UNSIGNED PRIMARY KEY);
INSERT IGNORE INTO tmp_test_teams SELECT team_a_id FROM tmp_test_matches;
INSERT IGNORE INTO tmp_test_teams SELECT team_b_id FROM tmp_test_matches;
CREATE TEMPORARY TABLE tmp_test_all_teams AS
SELECT id, ROW_NUMBER() OVER (ORDER BY id)-1 AS rn FROM teams;
CREATE TEMPORARY TABLE tmp_test_unassigned AS
SELECT p.id, ROW_NUMBER() OVER (ORDER BY p.id)-1 AS rn FROM players p
WHERE NOT EXISTS (SELECT 1 FROM team_players tp WHERE tp.player_id=p.id);
CREATE TEMPORARY TABLE tmp_test_champions AS
SELECT id, ROW_NUMBER() OVER (ORDER BY id)-1 AS rn FROM champions;

SET @test_team_count = (SELECT COUNT(*) FROM tmp_test_all_teams);
SET @test_champion_count = (SELECT COUNT(*) FROM tmp_test_champions);

START TRANSACTION;

-- Synthetic historical affiliation: assignment is NOT sourced from Cito.
INSERT INTO team_players (team_id,player_id,joined_at,left_at)
SELECT t.id,p.id,'2020-01-01 00:00:00',NULL
FROM tmp_test_unassigned p JOIN tmp_test_all_teams t
ON t.rn=MOD(p.rn,@test_team_count);

-- Five identifiable fictional players per participating team, used in trial games.
INSERT INTO players (nickname)
SELECT CONCAT('TEST roster T',t.id,' P',n.n+1) FROM tmp_test_teams t
JOIN tmp_test_numbers n ON n.n<5;
INSERT INTO team_players (team_id,player_id,joined_at,left_at)
SELECT t.id,p.id,'2020-01-01 00:00:00',NULL FROM tmp_test_teams t
JOIN tmp_test_numbers n ON n.n<5
JOIN players p ON p.nickname=CONCAT('TEST roster T',t.id,' P',n.n+1);

-- Independent fictional reference rows; TEST prefix identifies their origin.
INSERT INTO coaches (name,nickname,nationality)
SELECT CONCAT('TEST Coach ',LPAD(n+1,3,'0')),CONCAT('TEST-C',LPAD(n+1,3,'0')),'Fictional' FROM tmp_test_numbers;
INSERT INTO team_coaches (team_id,coach_id,joined_at,left_at)
SELECT t.id,c.id,'2020-01-01 00:00:00',NULL FROM tmp_test_numbers n
JOIN coaches c ON c.name=CONCAT('TEST Coach ',LPAD(n.n+1,3,'0'))
JOIN tmp_test_all_teams t ON t.rn=MOD(n.n,@test_team_count);

-- One venue per tournament with no venue, so every generated venue is used.
INSERT INTO venues (name,city,country,capacity)
SELECT CONCAT('TEST Arena T',id),'Test City','Fictional',5000+MOD(id,20)*500
FROM tournaments WHERE venue_id IS NULL;
UPDATE tournaments t JOIN venues v ON v.name=CONCAT('TEST Arena T',t.id)
SET t.venue_id=v.id WHERE t.venue_id IS NULL;

-- Ten fictional patches; each is used by a selected match's synthetic games.
INSERT INTO patches (version,release_date)
SELECT CONCAT('TEST-',LPAD(n+1,3,'0')),'2020-01-01' FROM tmp_test_numbers WHERE n<10;
INSERT INTO items (external_item_id,name,description,gold_cost)
SELECT NULL,CONCAT('TEST Item ',LPAD(n+1,3,'0')),'Fictional item for GameHub test data',500+25*n FROM tmp_test_numbers;

-- Use the minimum series length, so each already-recorded match winner wins all
-- generated games. Each game is 35 minutes; match start and game times are synthetic.
INSERT INTO games (match_id,game_number,winner_team_id,started_at,ended_at,patch_id)
SELECT m.id,n.n+1,m.winner_team_id,
DATE_ADD(m.scheduled_at,INTERVAL (n.n*45) MINUTE),
DATE_ADD(m.scheduled_at,INTERVAL (n.n*45+35) MINUTE),
p.id
FROM tmp_test_matches m JOIN tmp_test_numbers n
ON n.n < CASE m.format WHEN 'BO1' THEN 1 WHEN 'BO3' THEN 2 WHEN 'BO5' THEN 3 END
JOIN patches p ON p.version=CONCAT('TEST-',LPAD(1+MOD(m.id,10),3,'0'));

-- Ten synthetic participants per game; champion and K/D/A choices are test data.
INSERT INTO player_game_stats (game_id,player_id,team_id,champion_id,kills,deaths,assists)
SELECT g.id,p.id,t.id,c.id,MOD(g.id+n.n+t.id,12),MOD(g.id+n.n,8),MOD(g.id+2*n.n,18)
FROM tmp_test_matches m JOIN games g ON g.match_id=m.id
JOIN tmp_test_teams t ON t.id IN (m.team_a_id,m.team_b_id)
JOIN tmp_test_numbers n ON n.n<5
JOIN players p ON p.nickname=CONCAT('TEST roster T',t.id,' P',n.n+1)
JOIN tmp_test_champions c ON c.rn=MOD(g.id+n.n+CASE WHEN t.id=m.team_a_id THEN 0 ELSE 5 END,@test_champion_count);

-- Six synthetic items per generated player's game; cyclic assignment uses all 100.
INSERT INTO player_game_items (game_id,player_id,item_slot,item_id)
SELECT s.game_id,s.player_id,n.n+1,i.id
FROM player_game_stats s JOIN games g ON g.id=s.game_id
JOIN tmp_test_matches m ON m.id=g.match_id
JOIN tmp_test_numbers n ON n.n<6
JOIN items i ON i.name=CONCAT('TEST Item ',LPAD(1+MOD(s.player_id*6+n.n,100),3,'0'));
COMMIT;
