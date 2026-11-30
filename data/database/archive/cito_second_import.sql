-- Cito API: validated completed matches, second batch retrieved 2026-11-30.
-- Match metadata only; game results and statistics are not included.
-- Existing teams are matched by name. Tournament names must be unambiguous.
-- registered_at records import time, not the actual registration date.
-- Match identity is approximated by tournament, teams and scheduled time.
USE gameHub;
START TRANSACTION;

-- Cito match: lol-off-acl26fall-final-boss-esports-vs-dorado-gaming-white-2026-11-30-bdb3f5d24efd
INSERT INTO teams (name, short_name) SELECT CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4), CONVERT(0x46494e414c2d424f53532d4553504f525453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f7261646f2047616d696e67205768697465 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e67205768697465 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e67205768697465 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d33302030313a32363a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d33302030313a32363a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-classic-esports-red-vs-nine-lives-esports-2026-11-30-5b58aa4ce163
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436c6173736963206553706f72747320526564 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320526564 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320526564 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d33302030313a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d33302030313a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-contingent-esports-vs-ccg-esports-2026-11-30-8b6b08631f8c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4), CONVERT(0x434f4e54 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x434347204573706f727473 USING utf8mb4), CONVERT(0x434347 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x434347204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x434347204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d33302030313a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d33302030313a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-4-1-3e9155c52e93
INSERT INTO teams (name, short_name) SELECT CONVERT(0x54756e67205361687572204d6964 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x54756e67205361687572204d6964 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x54756e67205361687572204d6964 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x423255 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x423255 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x423255 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32392031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32392031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-grand-final-1-9d240ea1ef62
INSERT INTO teams (name, short_name) SELECT CONVERT(0x484d424c45 USING utf8mb4), CONVERT(0x484d42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x474f4e474a49 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32392030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32392030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-zena-vs-fsk-2026-11-28-bff1f61b5a8e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x466f7273616b656e USING utf8mb4), CONVERT(0x46534b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x466f7273616b656e USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x466f7273616b656e USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32382031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32382031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-docisk-vs-gob-2026-11-28-73a3e11193d5
INSERT INTO teams (name, short_name) SELECT CONVERT(0x444f4349534b USING utf8mb4), CONVERT(0x444f43 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x444f4349534b USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x444f4349534b USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4), CONVERT(0x474f42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32382031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32382031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-finals-1-fb8bef42df85
INSERT INTO teams (name, short_name) SELECT CONVERT(0x504349464943204573706f727473 USING utf8mb4), CONVERT(0x504346 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0xc387616bc4b16c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32382031313a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32382031313a33303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-francesinhas-vs-sawadika-2026-11-28-8ce7c0c7b29b
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4672616e636573696e686173 USING utf8mb4), CONVERT(0x46434e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5361776164696b61 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32382031303a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32382031303a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-power-rangers-vs-bubliki-2026-11-27-79fae023ab5b
INSERT INTO teams (name, short_name) SELECT CONVERT(0x506f7765722052616e67657273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4275626c696b69 USING utf8mb4), CONVERT(0x42424b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32372031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32372031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-francesinhas-vs-zena-2026-11-26-5c2b7c9dd2ba
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4672616e636573696e686173 USING utf8mb4), CONVERT(0x46434e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32362031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32362031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-bomba-team-vs-power-rangers-2026-11-26-82544a20cf9d
INSERT INTO teams (name, short_name) SELECT CONVERT(0x424f4d4241205465616d USING utf8mb4), CONVERT(0x424f4f4d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x424f4d4241205465616d USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x424f4d4241205465616d USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x506f7765722052616e67657273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32362031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32362031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dorado-gaming-black-vs-deathmark-e-sports-2026-11-26-5fc11eae6215
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32362030313a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32362030313a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-vfb-stuttgart-vs-arctic-pandas-oy-2026-11-25-db046a4287e3
INSERT INTO teams (name, short_name) SELECT CONVERT(0x56664220537475747467617274 USING utf8mb4), CONVERT(0x564642 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x56664220537475747467617274 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x56664220537475747467617274 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4172637469632050616e646173 USING utf8mb4), CONVERT(0x4150 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4172637469632050616e646173 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4172637469632050616e646173 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32352031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32352031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-wlgaming-esports-vs-colossal-gaming-2026-11-25-f8f295d61cc0
INSERT INTO teams (name, short_name) SELECT CONVERT(0x574c47616d696e67 USING utf8mb4), CONVERT(0x574c47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x574c47616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x574c47616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4), CONVERT(0x4347 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32352031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32352031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-bubliki-vs-sawadika-2026-11-24-fe8859da3c6c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4275626c696b69 USING utf8mb4), CONVERT(0x42424b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5361776164696b61 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32352031333a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32352031333a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-gob-vs-regnum4games-2026-11-24-a5b933b7ab49
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4), CONVERT(0x474f42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x7265676e756d3467616d6573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x7265676e756d3467616d6573 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x7265676e756d3467616d6573 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32342031393a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32342031393a33303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-docisk-vs-cult-of-wildenbruch-2026-11-24-bf5428e8769e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x444f4349534b USING utf8mb4), CONVERT(0x444f43 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x444f4349534b USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x444f4349534b USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32342031303a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32342031303a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-regnum4games-vs-vfb-stuttgart-2026-11-23-8bd90111761c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x7265676e756d3467616d6573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x7265676e756d3467616d6573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x7265676e756d3467616d6573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x56664220537475747467617274 USING utf8mb4), CONVERT(0x564642 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x56664220537475747467617274 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x56664220537475747467617274 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32332031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32332031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-bubliki-vs-cult-of-wildenbruch-2026-11-23-76e0d5a6bfe9
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4275626c696b69 USING utf8mb4), CONVERT(0x42424b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32332031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32332031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-colossal-gaming-vs-sawadika-2026-11-23-00e4a676ce9b
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4), CONVERT(0x4347 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5361776164696b61 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32332031333a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32332031333a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-gob-vs-bomba-team-2026-11-23-e70f304d0635
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4), CONVERT(0x474f42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x424f4d4241205465616d USING utf8mb4), CONVERT(0x424f4f4d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x424f4d4241205465616d USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x424f4d4241205465616d USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32332031303a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32332031303a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-gamers-collecting-club-esports-vs-jigglypuff-guild-2026-11-22-c7c049d35544
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32322032313a32323a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32322032313a32323a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-docisk-vs-francesinhas-2026-11-22-b342a058c546
INSERT INTO teams (name, short_name) SELECT CONVERT(0x444f4349534b USING utf8mb4), CONVERT(0x444f43 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x444f4349534b USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x444f4349534b USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4672616e636573696e686173 USING utf8mb4), CONVERT(0x46434e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32322031393a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32322031393a33303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-2-4-7e72d90cb926
INSERT INTO teams (name, short_name) SELECT CONVERT(0x32204d617373697665 USING utf8mb4), CONVERT(0x324d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4), CONVERT(0x4c554e442d4553504f5254532d4f5247414e495a USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32322031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32322031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-vlr-vs-arctic-pandas-oy-2026-11-22-3dae937abf02
INSERT INTO teams (name, short_name) SELECT CONVERT(0x56616c6572696f6e USING utf8mb4), CONVERT(0x564c52 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x56616c6572696f6e USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x56616c6572696f6e USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4172637469632050616e646173 USING utf8mb4), CONVERT(0x4150 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4172637469632050616e646173 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4172637469632050616e646173 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32322031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32322031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpls5-fsk-vs-power-rangers-2026-11-22-5f65ef47e2b4
INSERT INTO teams (name, short_name) SELECT CONVERT(0x466f7273616b656e USING utf8mb4), CONVERT(0x46534b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x466f7273616b656e USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x466f7273616b656e USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x506f7765722052616e67657273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32322031303a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32322031303a30303a3030 USING utf8mb4));

-- Cito match: lol-off-legends-premier-league-season-5-round-1-8-07b3ac3ca712
INSERT INTO teams (name, short_name) SELECT CONVERT(0x56664220537475747467617274 USING utf8mb4), CONVERT(0x564642 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x56664220537475747467617274 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x56664220537475747467617274 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4), CONVERT(0x474f42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x446f6d696e696f6e20476f626c696e73 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-nova2026-bo3-134817
INSERT INTO teams (name, short_name) SELECT CONVERT(0x534b2047616d696e6720417661726f7361 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x534b2047616d696e6720417661726f7361 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x534b2047616d696e6720417661726f7361 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x546865205369782054756e672054756e672054756e6720536168757273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x546865205369782054756e672054756e672054756e6720536168757273 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x546865205369782054756e672054756e672054756e6720536168757273 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4e6f766120536572696573203230323620506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4e6f766120536572696573203230323620506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4e6f766120536572696573203230323620506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-4-2-f3a91d4d4d48
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x474f4e474a49 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-2-3-096a29c7e0d0
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x547572626f2047616d696e67 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x547572626f2047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x547572626f2047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-nova2026-bo3-134816
INSERT INTO teams (name, short_name) SELECT CONVERT(0x566974616c69747920526973696e672042656573 USING utf8mb4), CONVERT(0x565242 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x566974616c69747920526973696e672042656573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x566974616c69747920526973696e672042656573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d656e74616c2052757368 USING utf8mb4), CONVERT(0x4d52 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d656e74616c2052757368 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4d656e74616c2052757368 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4e6f766120536572696573203230323620506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4e6f766120536572696573203230323620506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4e6f766120536572696573203230323620506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-hellenic-legends-league-2026-season-super-cup-stage-1-round-2-3-ba395da30dcb
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d205068616e7461736d61 USING utf8mb4), CONVERT(0x5450 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d205068616e7461736d61 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d205068616e7461736d61 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x416c70686120496d70616374 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x416c70686120496d70616374 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x416c70686120496d70616374 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-legends-premier-league-season-5-round-1-7-32d8de578b8b
INSERT INTO teams (name, short_name) SELECT CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x43756c74206f662057696c64656e6272756368 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5361776164696b61 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5361776164696b61 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312031353a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031353a33303a3030 USING utf8mb4));

-- Cito match: lol-off-legends-premier-league-season-5-round-1-6-ddc498d61ec7
INSERT INTO teams (name, short_name) SELECT CONVERT(0x506f7765722052616e67657273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x506f7765722052616e67657273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4172637469632050616e646173 USING utf8mb4), CONVERT(0x4150 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4172637469632050616e646173 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4172637469632050616e646173 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312031333a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312031333a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-stasis-gaming-vs-university-of-pikeville-2026-11-21-866dca69e30d
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5374617369732047616d696e67 USING utf8mb4), CONVERT(0x5354415349532d47414d494e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5374617369732047616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5374617369732047616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312030323a33383a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030323a33383a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-university-of-california-berkeley-vs-san-jose-state-university-2026-11-21-21705eb8e6b8
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312030313a35393a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a35393a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dragon-ascendant-nap-vs-team-samsara-bloom-2026-11-21-f494e12a2508
INSERT INTO teams (name, short_name) SELECT CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4), CONVERT(0x5445414d2d53414d534152412d424c4f4f4d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312030313a34323a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a34323a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-kits-esports-vs-andromeda-esports-2026-11-21-6d6000fdbb0f
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b697473204573706f727473 USING utf8mb4), CONVERT(0x4b495453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b697473204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b697473204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312030313a32393a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a32393a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-conviction-calamity-vs-meebos-weebos-2026-11-21-051ab9a551c7
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d6565626f277320576565626f73 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d6565626f277320576565626f73 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4d6565626f277320576565626f73 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312030313a31363a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a31363a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-nle-kittens-vs-dragon-ascendant-esports-2026-11-21-fd206c0c8996
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e4c45204b697474656e73 USING utf8mb4), CONVERT(0x4e4c452d4b495454454e53 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e4c45204b697474656e73 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e4c45204b697474656e73 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4), CONVERT(0x445241474f4e2d415343454e44414e542d455350 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312030313a31333a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a31333a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-have-j-bs-vs-blue-2026-11-21-ac4d5a811743
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48617665204a2d6273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48617665204a2d6273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x48617665204a2d6273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x426c7565204f74746572 USING utf8mb4), CONVERT(0x424c5545 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x426c7565204f74746572 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x426c7565204f74746572 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32312030313a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-team-samsara-vs-team-six-gaming-2026-11-21-a9d6a08b884a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2053616d73617261 USING utf8mb4), CONVERT(0x5445414d2d53414d53415241 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2053616d73617261 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2053616d73617261 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4), CONVERT(0x5445414d2d5349582d47414d494e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32312030313a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32312030313a30303a3030 USING utf8mb4));

-- Cito match: lol-off-legends-premier-league-season-5-round-1-4-65dccef9a85c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x7265676e756d3467616d6573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x7265676e756d3467616d6573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x7265676e756d3467616d6573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4672616e636573696e686173 USING utf8mb4), CONVERT(0x46434e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4672616e636573696e686173 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d32302031393a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32302031393a33303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-3-1-aa896ee59100
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4), CONVERT(0x4d434b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x474f4e474a49 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32302031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32302031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-legends-premier-league-season-5-round-1-3-152a2b2d50cb
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4275626c696b69 USING utf8mb4), CONVERT(0x42424b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4275626c696b69 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32302031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32302031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-legends-premier-league-season-5-round-1-1-fa66efdbcd95
INSERT INTO teams (name, short_name) SELECT CONVERT(0x466f7273616b656e USING utf8mb4), CONVERT(0x46534b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x466f7273616b656e USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x466f7273616b656e USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4), CONVERT(0x4347 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6c6f7373616c2047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c6567656e6473205072656d696572204c656167756520536561736f6e2035 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d32302031303a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d32302031303a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-2-2-e9baeb42e7a1
INSERT INTO teams (name, short_name) SELECT CONVERT(0x32204d617373697665 USING utf8mb4), CONVERT(0x324d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x423255 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x423255 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x423255 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31392031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31392031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-round-2-2-50d6543d6f10
INSERT INTO teams (name, short_name) SELECT CONVERT(0xc387616bc4b16c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4), CONVERT(0x5355 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31392031353a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31392031353a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-blue-vs-team-samsara-2026-11-19-4a2e8a7911ab
INSERT INTO teams (name, short_name) SELECT CONVERT(0x426c7565204f74746572 USING utf8mb4), CONVERT(0x424c5545 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x426c7565204f74746572 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x426c7565204f74746572 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2053616d73617261 USING utf8mb4), CONVERT(0x5445414d2d53414d53415241 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2053616d73617261 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2053616d73617261 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31392030313a33313a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31392030313a33313a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dragon-ascendant-esports-vs-dorado-gaming-white-2026-11-18-7ed3aad812a8
INSERT INTO teams (name, short_name) SELECT CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4), CONVERT(0x445241474f4e2d415343454e44414e542d455350 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f7261646f2047616d696e67205768697465 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e67205768697465 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e67205768697465 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31382030313a33343a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31382030313a33343a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-2-1-ff90b813c6fe
INSERT INTO teams (name, short_name) SELECT CONVERT(0x54756e67205361687572204d6964 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x54756e67205361687572204d6964 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x54756e67205361687572204d6964 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31372031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31372031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-round-1-3-46cee0953bc6
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42616c7461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4), CONVERT(0x5355 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31372031373a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31372031373a33303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-round-2-1-568bc1fc504d
INSERT INTO teams (name, short_name) SELECT CONVERT(0xc387616bc4b16c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x504349464943204573706f727473 USING utf8mb4), CONVERT(0x504346 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31372031343a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31372031343a33303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-round-1-2-a7d2f3705234
INSERT INTO teams (name, short_name) SELECT CONVERT(0xc387616bc4b16c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42616c7461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31362031373a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31362031373a33303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-round-1-1-58a16c9bcf43
INSERT INTO teams (name, short_name) SELECT CONVERT(0x504349464943204573706f727473 USING utf8mb4), CONVERT(0x504346 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4), CONVERT(0x5355 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31362031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31362031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dorado-gaming-black-vs-jigglypuff-guild-2026-11-16-473af7827c81
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31362030313a31343a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31362030313a31343a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-1-6-207cd3397b2e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4), CONVERT(0x4e4f52544845524e2d574f4c5645532d4553504f USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x547572626f2047616d696e67 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x547572626f2047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x547572626f2047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31352031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31352031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-1-5-f5d6ede34efb
INSERT INTO teams (name, short_name) SELECT CONVERT(0x466c616d652068617264 USING utf8mb4), CONVERT(0x464c48 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x466c616d652068617264 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x466c616d652068617264 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4), CONVERT(0x4c554e442d4553504f5254532d4f5247414e495a USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31352031373a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31352031373a33303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-4-1-87207fad761c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x484d424c45 USING utf8mb4), CONVERT(0x484d42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31352031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31352031373a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095133
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47656e2e47204573706f727473 USING utf8mb4), CONVERT(0x47454e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47656e2e47204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x47656e2e47204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4), CONVERT(0x424c47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31342032303a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342032303a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-university-of-california-berkeley-vs-dragon-ascendant-nap-2026-11-14-2f1c8ccb3b3d
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31342030313a35373a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a35373a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-kitchen-utensil-vs-team-six-gaming-2026-11-14-8926ec75b15c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b69746368656e205574656e73696c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b69746368656e205574656e73696c USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b69746368656e205574656e73696c USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4), CONVERT(0x5445414d2d5349582d47414d494e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31342030313a35313a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a35313a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-andromeda-esports-vs-stasis-gaming-2026-11-14-22910d119594
INSERT INTO teams (name, short_name) SELECT CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5374617369732047616d696e67 USING utf8mb4), CONVERT(0x5354415349532d47414d494e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5374617369732047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5374617369732047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31342030313a34363a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a34363a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-deathmark-e-sports-vs-team-samsara-bloom-2026-11-14-f5fe1eee5335
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4), CONVERT(0x5445414d2d53414d534152412d424c4f4f4d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31342030313a32353a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a32353a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-have-j-bs-vs-conviction-calamity-2026-11-14-fb92f076e2cc
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48617665204a2d6273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48617665204a2d6273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x48617665204a2d6273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31342030313a31383a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a31383a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-milk-esports-vs-nle-kittens-2026-11-14-21058ed1a623
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d696c6b204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d696c6b204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d696c6b204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e4c45204b697474656e73 USING utf8mb4), CONVERT(0x4e4c452d4b495454454e53 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e4c45204b697474656e73 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e4c45204b697474656e73 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31342030313a31353a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a31353a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-nine-lives-esports-vs-final-boss-esports-2026-11-14-1534c3447a79
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4), CONVERT(0x46494e414c2d424f53532d4553504f525453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31342030313a31303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a31303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-classic-esports-gold-vs-ccg-esports-2026-11-14-a66bb4e445a7
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436c6173736963206553706f72747320476f6c64 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320476f6c64 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320476f6c64 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x434347204573706f727473 USING utf8mb4), CONVERT(0x434347 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x434347204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x434347204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31342030313a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31342030313a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-san-jose-state-university-vs-gamers-collecting-club-esports-2026-11-13-5bd3d1d7950a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31332031393a32323a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31332031393a32323a3030 USING utf8mb4));

-- Cito match: lol-off-hellenic-legends-league-2026-season-super-cup-stage-1-round-1-4-dfd1dfd263e6
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48656c6c205a65726f4c6167 USING utf8mb4), CONVERT(0x48454c4c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48656c6c205a65726f4c6167 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x48656c6c205a65726f4c6167 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e65772047656e65726174696f6e2047616d696e67 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e65772047656e65726174696f6e2047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e65772047656e65726174696f6e2047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31332031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31332031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-hellenic-legends-league-2026-season-super-cup-stage-1-round-1-3-111de8fb080c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x414c4d4f20506c6179657273 USING utf8mb4), CONVERT(0x414c4d4f USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x414c4d4f20506c6179657273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x414c4d4f20506c6179657273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x416c70686120496d70616374 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x416c70686120496d70616374 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x416c70686120496d70616374 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31332031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31332031363a30303a3030 USING utf8mb4));

-- Cito match: lol-match-117393592614464360
INSERT INTO teams (name, short_name) SELECT CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4), CONVERT(0x534757 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4465746f6e6174696f4e20466f6375734d65 USING utf8mb4), CONVERT(0x44464d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4465746f6e6174696f4e20466f6375734d65 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4465746f6e6174696f4e20466f6375734d65 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31332030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31332030363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-university-of-pikeville-vs-contingent-esports-2026-11-13-12498e02ecfa
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4), CONVERT(0x434f4e54 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31332030313a35333a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31332030313a35333a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-kits-esports-vs-next-level-esports-2026-11-13-a1e1d48e6db9
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b697473204573706f727473 USING utf8mb4), CONVERT(0x4b495453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b697473204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b697473204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e657874204c6576656c204573706f727473 USING utf8mb4), CONVERT(0x4e4558542d4c4556454c2d4553504f525453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e657874204c6576656c204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e657874204c6576656c204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31332030313a35303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31332030313a35303a3030 USING utf8mb4));

-- Cito match: lol-off-hellenic-legends-league-2026-season-super-cup-stage-1-round-2-1-8826f70ae5fd
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47616d657370616365204d2e432e USING utf8mb4), CONVERT(0x47534d43 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47616d657370616365204d2e432e USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x47616d657370616365204d2e432e USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5370617274616e73204555 USING utf8mb4), CONVERT(0x53504152 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5370617274616e73204555 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5370617274616e73204555 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31322031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31322031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-5-3-c7bc8ba3eca6
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d41 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d42 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31322031323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31322031323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-5-2-ed129c553939
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4), CONVERT(0x4c4e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556c747261205072696d65 USING utf8mb4), CONVERT(0x5550 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31322030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31322030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-5-1-c39be45ccbfd
INSERT INTO teams (name, short_name) SELECT CONVERT(0x576569626f47616d696e67 USING utf8mb4), CONVERT(0x574247 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4f68204d7920476f64 USING utf8mb4), CONVERT(0x4f4d47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31322030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31322030363a30303a3030 USING utf8mb4));

-- Cito match: lol-match-117393592614464354
INSERT INTO teams (name, short_name) SELECT CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4), CONVERT(0x534757 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f7468696e2748657265 USING utf8mb4), CONVERT(0x4e5448 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f7468696e2748657265 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f7468696e2748657265 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31322030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31322030363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-kitchen-utensil-vs-conviction-calamity-2026-11-12-47f88203f48e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b69746368656e205574656e73696c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b69746368656e205574656e73696c USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b69746368656e205574656e73696c USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6e76696374696f6e2043616c616d697479 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31322030313a31373a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31322030313a31373a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-2-4-68be5c849381
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d204171756120415344 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d204171756120415344 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d204171756120415344 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x474f4e474a49 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31312031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-3-1-83e272567e9e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4), CONVERT(0x5355 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x426c61646573206f662056616c6f72 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x426c61646573206f662056616c6f72 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x426c61646573206f662056616c6f72 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31312031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-3-2-b58ab9fe87ed
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42616c7461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31312031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-4-3-38fd6153605f
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d41 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4), CONVERT(0x4c4e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31312031323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312031323a30303a3030 USING utf8mb4));

-- Cito match: lol-match-117393592614464348
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47726f756e64205a65726f2047616d696e67 USING utf8mb4), CONVERT(0x475a USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47726f756e64205a65726f2047616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x47726f756e64205a65726f2047616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4672616e6b204573706f727473 USING utf8mb4), CONVERT(0x46414b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4672616e6b204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4672616e6b204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31312030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-4-2-9ae0e6f704ce
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556c747261205072696d65 USING utf8mb4), CONVERT(0x5550 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4f68204d7920476f64 USING utf8mb4), CONVERT(0x4f4d47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31312030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-4-1-c4339139598e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d42 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x576569626f47616d696e67 USING utf8mb4), CONVERT(0x574247 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31312030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31312030363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-1-4-b0e72ec8b2d9
INSERT INTO teams (name, short_name) SELECT CONVERT(0x32204d617373697665 USING utf8mb4), CONVERT(0x324d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4), CONVERT(0x4e4f52544845524e2d574f4c5645532d4553504f USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31302031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-2-3-373c6897a304
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4875736b696573204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4875736b696573204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4875736b696573204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4), CONVERT(0x4d434b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-2-4-8ca1931aa444
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x504349464943204573706f727473 USING utf8mb4), CONVERT(0x504346 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-2-3-591a58e7d9e0
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42616c7461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x424144494c4552 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x424144494c4552 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x424144494c4552 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31302031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-2-1-8b793fc85cbc
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4), CONVERT(0x5355 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4176656c6c61205355204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0xc387616bc4b16c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-2-2-6813cbc656f7
INSERT INTO teams (name, short_name) SELECT CONVERT(0x426c61646573206f662056616c6f72 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x426c61646573206f662056616c6f72 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x426c61646573206f662056616c6f72 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4275736869646f2057696c6463617473 USING utf8mb4), CONVERT(0x4257 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4275736869646f2057696c6463617473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4275736869646f2057696c6463617473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31302031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-3-3-5dfdc971a12e
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d41 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4f68204d7920476f64 USING utf8mb4), CONVERT(0x4f4d47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302031323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302031323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-3-2-b9afccdb8ec5
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d42 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4), CONVERT(0x4c4e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302030393a30303a3030 USING utf8mb4));

-- Cito match: lol-match-117393592614464342
INSERT INTO teams (name, short_name) SELECT CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4), CONVERT(0x534757 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x536169676f6e2057617272696f72 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2047726f6d70 USING utf8mb4), CONVERT(0x54474d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2047726f6d70 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2047726f6d70 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31302030383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302030383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-3-1-569f21b8b3bb
INSERT INTO teams (name, short_name) SELECT CONVERT(0x576569626f47616d696e67 USING utf8mb4), CONVERT(0x574247 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556c747261205072696d65 USING utf8mb4), CONVERT(0x5550 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d31302030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302030363a30303a3030 USING utf8mb4));

-- Cito match: lol-match-117393592614464336
INSERT INTO teams (name, short_name) SELECT CONVERT(0x46454e4e454c USING utf8mb4), CONVERT(0x464c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x46454e4e454c USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x46454e4e454c USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f7468696e2748657265 USING utf8mb4), CONVERT(0x4e5448 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f7468696e2748657265 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f7468696e2748657265 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c63702050726f6d6f74696f6e2032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302030353a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302030353a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-milk-esports-vs-final-boss-esports-2026-11-10-bd00d4871771
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d696c6b204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d696c6b204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d696c6b204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4), CONVERT(0x46494e414c2d424f53532d4553504f525453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x46696e616c20426f7373204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d31302030313a31373a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d31302030313a31373a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-1-3-723cab124a8a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f206d6163726f204f6e6c79205669626573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42616c7461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42616c7461204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30392031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30392031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-1-4-3cfff01eb869
INSERT INTO teams (name, short_name) SELECT CONVERT(0x504349464943204573706f727473 USING utf8mb4), CONVERT(0x504346 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x504349464943204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x424144494c4552 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x424144494c4552 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x424144494c4552 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30392031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30392031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-gg-arena-by-teknosa-season-2-day-1-2-1924cd87ee7a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4275736869646f2057696c6463617473 USING utf8mb4), CONVERT(0x4257 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4275736869646f2057696c6463617473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4275736869646f2057696c6463617473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0xc387616bc4b16c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0xc387616bc4b16c USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4747204172656e612062792054656b6e6f736120536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30392031343a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30392031343a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-2-3-fbe16797760f
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4), CONVERT(0x4c4e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4f68204d7920476f64 USING utf8mb4), CONVERT(0x4f4d47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30392031323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30392031323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-2-2-024fcd61f1b3
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d41 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x576569626f47616d696e67 USING utf8mb4), CONVERT(0x574247 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30392030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30392030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-2-1-ca78b46eb970
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d42 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556c747261205072696d65 USING utf8mb4), CONVERT(0x5550 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30392030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30392030363a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095121
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5431 USING utf8mb4), CONVERT(0x5431 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5431 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5431 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4), CONVERT(0x424c47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382032323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-kits-esports-vs-contingent-esports-2026-11-08-88d1ca4e2443
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b697473204573706f727473 USING utf8mb4), CONVERT(0x4b495453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b697473204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b697473204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4), CONVERT(0x434f4e54 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436f6e74696e67656e74204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30382032313a33313a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382032313a33313a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-1-3-f1b995a35f1a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x423255 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x423255 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x423255 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x547572626f2047616d696e67 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x547572626f2047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x547572626f2047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30382031383a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382031383a33303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-1-2-b4343c082114
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4), CONVERT(0x4c554e442d4553504f5254532d4f5247414e495a USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e647176697374204461726b73696465 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382031383a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382031383a33303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-1-6-7a95c5258581
INSERT INTO teams (name, short_name) SELECT CONVERT(0x544954414e53 USING utf8mb4), CONVERT(0x545453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x544954414e53 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x544954414e53 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x474f4e474a49 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-1-3-c38f78aa1620
INSERT INTO teams (name, short_name) SELECT CONVERT(0x576569626f47616d696e67 USING utf8mb4), CONVERT(0x574247 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x576569626f47616d696e67 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4), CONVERT(0x4c4e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x53757a686f75204c4e47204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382031323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382031323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-2026-asia-esports-championship-group-b-5-bd6d8e0988df
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53686968204873696e204d656f77204d656f77 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53686968204873696e204d656f77204d656f77 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x53686968204873696e204d656f77204d656f77 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b52e8bf8ee7a59ee99a8a USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b52e8bf8ee7a59ee99a8a USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4b52e8bf8ee7a59ee99a8a USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO1', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-1-2-295246e71414
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d42 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d42 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4f68204d7920476f64 USING utf8mb4), CONVERT(0x4f4d47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4f68204d7920476f64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30382030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-2026-asia-esports-championship-group-b-2-bc208ef1c10a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b52e8bf8ee7a59ee99a8a USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b52e8bf8ee7a59ee99a8a USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b52e8bf8ee7a59ee99a8a USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5765737420506f696e74204573706f727473205068696c697070696e6573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5765737420506f696e74204573706f727473205068696c697070696e6573 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5765737420506f696e74204573706f727473205068696c697070696e6573 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO1', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30382030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382030363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lpl-youth-academy-2026-day-1-1-531cce5d88ea
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c59412d41 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4c59412d41 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556c747261205072696d65 USING utf8mb4), CONVERT(0x5550 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x556c747261205072696d65 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c504c20596f7574682041636164656d792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382030363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382030363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-2026-asia-esports-championship-group-b-1-369197e2eef2
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53686968204873696e204d656f77204d656f77 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53686968204873696e204d656f77204d656f77 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x53686968204873696e204d656f77204d656f77 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5765737420506f696e74204573706f727473205068696c697070696e6573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5765737420506f696e74204573706f727473205068696c697070696e6573 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5765737420506f696e74204573706f727473205068696c697070696e6573 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41736961204573706f727473204368616d70696f6e736869702032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO1', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30382030353a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382030353a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lck-academy-series-2026-season-2nd-championship-playoffs-round-3-2-741bdbbea95c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30382030353a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30382030353a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095127
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47656e2e47204573706f727473 USING utf8mb4), CONVERT(0x47454e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47656e2e47204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x47656e2e47204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x496e7669637475732047616d696e67 USING utf8mb4), CONVERT(0x4947 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x496e7669637475732047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x496e7669637475732047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372032323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-playoffs-round-1-1-8ccf99f752a3
INSERT INTO teams (name, short_name) SELECT CONVERT(0x466c616d652068617264 USING utf8mb4), CONVERT(0x464c48 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x466c616d652068617264 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x466c616d652068617264 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x54756e67205361687572204d6964 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x54756e67205361687572204d6964 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x54756e67205361687572204d6964 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x524956414c53204c454147554520536561736f6e203220506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30372031373a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372031373a33303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-1-5-12296ea910d7
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4), CONVERT(0x4d434b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x454b4f204573706f727473 USING utf8mb4), CONVERT(0x454b4f USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x454b4f204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x454b4f204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lck-academy-series-2026-season-2nd-championship-playoffs-round-2-3-ad8ec8891fc1
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48616e776861204c696665204573706f7274732041636164656d79 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48616e776861204c696665204573706f7274732041636164656d79 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x48616e776861204c696665204573706f7274732041636164656d79 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lck-academy-series-2026-season-2nd-championship-playoffs-round-3-1-9b375b08d684
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5431204573706f7274732041636164656d7920526f6f6b696573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5431204573706f7274732041636164656d7920526f6f6b696573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5431204573706f7274732041636164656d7920526f6f6b696573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030353a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030353a30303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-andromeda-esports-vs-classic-esports-gold-2026-11-07-a65cea11b463
INSERT INTO teams (name, short_name) SELECT CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x416e64726f6d656461204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436c6173736963206553706f72747320476f6c64 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320476f6c64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320476f6c64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30372030323a32353a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030323a32353a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dragon-ascendant-nap-vs-jigglypuff-guild-2026-11-07-c1c4179b0995
INSERT INTO teams (name, short_name) SELECT CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204e4150 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4a6967676c7970756666204775696c64 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30372030313a32373a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a32373a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-deathmark-e-sports-vs-san-jose-state-university-2026-11-07-deb36c075d9c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x44656174684d61726b20452d53706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x53616e204a6f736520537461746520556e6976657273697479 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030313a32373a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a32373a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dorado-gaming-black-vs-university-of-california-berkeley-2026-11-07-8ebc2a72de0b
INSERT INTO teams (name, short_name) SELECT CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x446f7261646f2047616d696e6720426c61636b USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662043616c69666f726e6961204265726b656c6579 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030313a32343a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a32343a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-have-j-bs-vs-team-six-gaming-2026-11-07-722b110bdf73
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48617665204a2d6273 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48617665204a2d6273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x48617665204a2d6273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4), CONVERT(0x5445414d2d5349582d47414d494e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d205369782047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030313a32333a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a32333a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-university-of-pikeville-vs-next-level-esports-2026-11-07-ea84161667ae
INSERT INTO teams (name, short_name) SELECT CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x556e6976657273697479206f662050696b6576696c6c65 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e657874204c6576656c204573706f727473 USING utf8mb4), CONVERT(0x4e4558542d4c4556454c2d4553504f525453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e657874204c6576656c204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e657874204c6576656c204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30372030313a32313a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a32313a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-ccg-esports-vs-stasis-gaming-2026-11-07-e9be51ffc9d5
INSERT INTO teams (name, short_name) SELECT CONVERT(0x434347204573706f727473 USING utf8mb4), CONVERT(0x434347 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x434347204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x434347204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5374617369732047616d696e67 USING utf8mb4), CONVERT(0x5354415349532d47414d494e47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5374617369732047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5374617369732047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030313a31363a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a31363a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-meebos-weebos-vs-team-samsara-2026-11-07-70b2523b666a
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d6565626f277320576565626f73 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d6565626f277320576565626f73 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d6565626f277320576565626f73 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2053616d73617261 USING utf8mb4), CONVERT(0x5445414d2d53414d53415241 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2053616d73617261 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2053616d73617261 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30372030313a31353a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a31353a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-nine-lives-esports-vs-nle-kittens-2026-11-07-5da820437bc4
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4e696e65204c69766573204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e4c45204b697474656e73 USING utf8mb4), CONVERT(0x4e4c452d4b495454454e53 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e4c45204b697474656e73 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e4c45204b697474656e73 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030313a31343a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a31343a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-dragon-ascendant-esports-vs-classic-esports-red-2026-11-07-c896418edd76
INSERT INTO teams (name, short_name) SELECT CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4), CONVERT(0x445241474f4e2d415343454e44414e542d455350 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x447261676f6e20417363656e64616e74204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x436c6173736963206553706f72747320526564 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320526564 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x436c6173736963206553706f72747320526564 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30372030313a31303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30372030313a31303a3030 USING utf8mb4));

-- Cito match: lol-off-acl26fall-team-samsara-bloom-vs-gamers-collecting-club-esports-2026-11-06-98c46b61ae6b
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4), CONVERT(0x5445414d2d53414d534152412d424c4f4f4d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d2053616d7361726120426c6f6f6d USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x47616d65727320436f6c6c656374696e6720436c7562204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x41434c20323032362046616c6c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x41434c20323032362046616c6c USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30362032323a31343a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30362032323a31343a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095103
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5431 USING utf8mb4), CONVERT(0x5431 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5431 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5431 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b61726d696e6520436f7270 USING utf8mb4), CONVERT(0x4b43 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b61726d696e6520436f7270 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4b61726d696e6520436f7270 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30362032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30362032323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-hellenic-legends-league-2026-season-super-cup-stage-1-round-1-2-4ad0d8eab8b6
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5370617274616e73204555 USING utf8mb4), CONVERT(0x53504152 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5370617274616e73204555 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5370617274616e73204555 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x566f72746578205265626f726e USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x566f72746578205265626f726e USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x566f72746578205265626f726e USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30362031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30362031363a30303a3030 USING utf8mb4));

-- Cito match: lol-off-hellenic-legends-league-2026-season-super-cup-stage-1-round-1-1-6400078f4cfc
INSERT INTO teams (name, short_name) SELECT CONVERT(0x54686550617261644f7820496e766164657273 USING utf8mb4), CONVERT(0x545058 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x54686550617261644f7820496e766164657273 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x54686550617261644f7820496e766164657273 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f7869756d USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f7869756d USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f7869756d USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x484c4c203230323620537570657220437570 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30362031363a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30362031363a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095097
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44706c7573204b4941 USING utf8mb4), CONVERT(0x444b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44706c7573204b4941 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x44706c7573204b4941 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4), CONVERT(0x424c47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30352032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30352032323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-2-2-62095d1a6a89
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d204171756120415344 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d204171756120415344 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d204171756120415344 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30352031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30352031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-2-1-67329038eaa6
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4875736b696573204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4875736b696573204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4875736b696573204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x484d424c45 USING utf8mb4), CONVERT(0x484d42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30352031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30352031373a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095115
INSERT INTO teams (name, short_name) SELECT CONVERT(0x47656e2e47204573706f727473 USING utf8mb4), CONVERT(0x47454e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x47656e2e47204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x47656e2e47204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c594f4e USING utf8mb4), CONVERT(0x4c594f4e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c594f4e USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c594f4e USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30342032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30342032323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-1-4-8edf5e3d0d7f
INSERT INTO teams (name, short_name) SELECT CONVERT(0x474f4e474a49 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x474f4e474a49 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x484d424c45 USING utf8mb4), CONVERT(0x484d42 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x484d424c45 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30342031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30342031393a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095109
INSERT INTO teams (name, short_name) SELECT CONVERT(0x544f50204553504f525453 USING utf8mb4), CONVERT(0x544553 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x544f50204553504f525453 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x544f50204553504f525453 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x496e7669637475732047616d696e67 USING utf8mb4), CONVERT(0x4947 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x496e7669637475732047616d696e67 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x496e7669637475732047616d696e67 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30332032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30332032323a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-1-2-10ebc38a08af
INSERT INTO teams (name, short_name) SELECT CONVERT(0x544954414e53 USING utf8mb4), CONVERT(0x545453 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x544954414e53 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x544954414e53 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4875736b696573204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4875736b696573204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4875736b696573204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30332031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30332031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-week-6-11-48485007d4f3
INSERT INTO teams (name, short_name) SELECT CONVERT(0x32204d617373697665 USING utf8mb4), CONVERT(0x324d USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x32204d617373697665 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4), CONVERT(0x4c554e442d4553504f5254532d4f5247414e495a USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30332031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30332031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-breeze-of-glory-2026-round-1-1-e5cf850331d8
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5a656e61204573706f727473 USING utf8mb4), CONVERT(0x5a454e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5a656e61204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4), CONVERT(0x4d434b USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4d61636b6f204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x427265657a65206f6620476c6f72792032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30332031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30332031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-week-6-10-ec4d1a5e86f5
INSERT INTO teams (name, short_name) SELECT CONVERT(0x526963682047616e672053776564656e USING utf8mb4), CONVERT(0x524943482d47414e472d53574544454e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x526963682047616e672053776564656e USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x526963682047616e672053776564656e USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4), CONVERT(0x4e4f52544845524e2d574f4c5645532d4553504f USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4e6f72746865726e20576f6c766573204573706f727473 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30312031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30312031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-week-6-9-539f5112dbfa
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b61726f6c696e65726e61 USING utf8mb4), CONVERT(0x4b41524f4c494e45524e41 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b61726f6c696e65726e61 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4b61726f6c696e65726e61 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4), CONVERT(0x4c554e442d4553504f5254532d4f5247414e495a USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c756e64204573706f727473204f7267616e697a6174696f6e204f4773 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30312031383a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30312031383a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-week-6-8-a2c693e5dd24
INSERT INTO teams (name, short_name) SELECT CONVERT(0x444d47204573706f7274732053776564656e USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x444d47204573706f7274732053776564656e USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x444d47204573706f7274732053776564656e USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x466c616d652068617264 USING utf8mb4), CONVERT(0x464c48 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x466c616d652068617264 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x466c616d652068617264 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31312d30312031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30312031373a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lck-academy-series-2026-season-2nd-championship-playoffs-round-2-2-e8ec1dcfac67
INSERT INTO teams (name, short_name) SELECT CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x44706c7573204b696120596f757468 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48616e776861204c696665204573706f7274732041636164656d79 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48616e776861204c696665204573706f7274732041636164656d79 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x48616e776861204c696665204573706f7274732041636164656d79 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30312030393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30312030393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-lck-academy-series-2026-season-2nd-championship-playoffs-round-2-1-0434eea301ba
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5431204573706f7274732041636164656d7920526f6f6b696573 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5431204573706f7274732041636164656d7920526f6f6b696573 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5431204573706f7274732041636164656d7920526f6f6b696573 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x48414e4a494e204252494f4e2041636164656d79 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x4c434b204153203230323620326e64204368616d70696f6e7368697020506c61796f666673 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO5', 'COMPLETED', @cito_team_0, CONVERT(0x323032362d31312d30312030353a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31312d30312030353a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095093
INSERT INTO teams (name, short_name) SELECT CONVERT(0x48616e776861204c696665204573706f727473 USING utf8mb4), CONVERT(0x484c45 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x48616e776861204c696665204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x48616e776861204c696665204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4), CONVERT(0x424c47 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x42494c4942494c492047414d494e47 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31302d33312032323a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31302d33312032323a30303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095089
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d4942522e4c4f53 USING utf8mb4), CONVERT(0x4d4c USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d4942522e4c4f53 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d4942522e4c4f53 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4c594f4e USING utf8mb4), CONVERT(0x4c594f4e USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4c594f4e USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4c594f4e USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31302d33312031393a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31302d33312031393a30303a3030 USING utf8mb4));

-- Cito match: lol-off-rivals-league-2026-season-season-2-week-6-7-c0823da1561c
INSERT INTO teams (name, short_name) SELECT CONVERT(0x5465616d204c75636964697479204573706f727473 USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x5465616d204c75636964697479204573706f727473 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x5465616d204c75636964697479204573706f727473 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x46726974742046616c6c USING utf8mb4), NULL WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x46726974742046616c6c USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x46726974742046616c6c USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x526976616c73204c6561677565203230323620536561736f6e2032 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31302d33312031373a33303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31302d33312031373a33303a3030 USING utf8mb4));

-- Cito match: lol-match-115660540726095085
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4d6f766973746172204b4f49 USING utf8mb4), CONVERT(0x4d4b4f49 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4d6f766973746172204b4f49 USING utf8mb4));
SET @cito_team_0 = (SELECT id FROM teams WHERE name = CONVERT(0x4d6f766973746172204b4f49 USING utf8mb4));
INSERT INTO teams (name, short_name) SELECT CONVERT(0x4b61726d696e6520436f7270 USING utf8mb4), CONVERT(0x4b43 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM teams WHERE name = CONVERT(0x4b61726d696e6520436f7270 USING utf8mb4));
SET @cito_team_1 = (SELECT id FROM teams WHERE name = CONVERT(0x4b61726d696e6520436f7270 USING utf8mb4));
INSERT INTO tournaments (name) SELECT CONVERT(0x576f726c64732032303236 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
SET @cito_tournament = (SELECT id FROM tournaments WHERE name = CONVERT(0x576f726c64732032303236 USING utf8mb4));
INSERT INTO tournament_teams (tournament_id, team_id) VALUES (@cito_tournament, @cito_team_0), (@cito_tournament, @cito_team_1) ON DUPLICATE KEY UPDATE team_id = VALUES(team_id);
INSERT INTO matches (tournament_id, team_a_id, team_b_id, format, status, winner_team_id, scheduled_at) SELECT @cito_tournament, @cito_team_0, @cito_team_1, 'BO3', 'COMPLETED', @cito_team_1, CONVERT(0x323032362d31302d33312031373a30303a3030 USING utf8mb4) WHERE NOT EXISTS (SELECT 1 FROM matches WHERE tournament_id = @cito_tournament AND team_a_id = @cito_team_0 AND team_b_id = @cito_team_1 AND scheduled_at = CONVERT(0x323032362d31302d33312031373a30303a3030 USING utf8mb4));

COMMIT;
