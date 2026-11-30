-- Cito API: validated completed matches, retrieved 2026-11-30.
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

COMMIT;
