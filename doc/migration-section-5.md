# 5. Migration

The migrator is part of the Spring Boot application and performs a one-time transfer from MySQL to MongoDB and Neo4j. The `migrate-mongo` and `migrate-neo4j` Spring profiles select the destination. Either destination can be selected separately, or both can be selected for the same run. When both profiles are active, MongoDB is migrated first, followed by Neo4j.

The common `MigrationRunner` reads the relevant MySQL tables into a single in-memory snapshot before writing to either destination. MySQL's repeatable-read transaction and consistent snapshot provide a shared view of the source data. Each destination has its own mapping and persistence code. MongoDB maps related rows into documents and embedded structures, while Neo4j maps rows into nodes, relationships and properties. Both destinations receive the existing user password hashes. The current application login still uses MySQL.

The runner logs the selected destinations and the number of source rows. Each migration logs its progress and result without printing row contents or password hashes. Neo4j writes and verifies its graph data within a transaction. Constraints are created before that transaction. MongoDB saves its collections in sequence without a single transaction across the migration. If it stops partway through, documents saved earlier remain and the destination may be partially migrated. A multi-document transaction would require a replica set or sharded cluster.

A rerun reads a new snapshot. MongoDB replaces documents with matching IDs but does not remove documents whose source rows have been deleted. Neo4j uses source keys to match existing graph elements and verifies the result. It can reject a rerun when existing graph data conflicts with the new snapshot or additional graph elements remain. The migrator does not continuously synchronize the databases.

The MySQL backup is a separate SQL dump used for recovery. The backup verification script restores the dump into a temporary MySQL server and checks selected table counts. The additional snapshot comparison script compares selected source and restored values while excluding password hashes from its output.

A controlled integration test simulates a failure when saving teams after a player has been written to an isolated MongoDB test database. The test verifies that the player remains and that no team was saved. A retry with the same source IDs verifies that one player and one team remain. The failure is injected into the test, while the player and team writes use MongoDB repositories.
