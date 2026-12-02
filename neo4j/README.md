# Neo4j player and team endpoints

The Neo4j controllers, services and repositories in this directory use the Neo4j driver. MySQL remains a separate data source; changes made through these endpoints are not synchronized to MySQL.

Player and team writes use a shared `GameHubCrudLock` node and transaction to allocate IDs after the largest migrated ID, reject duplicate names and prevent duplicate active memberships. The first write creates the `gamehub_crud_lock` uniqueness constraint; the Neo4j account therefore needs permission to create constraints. Existing migrated data must already have unique player IDs and team IDs, as established by the migration. The lock only coordinates this application's player and team writes; do not run the migrator or independent writers concurrently with them.

Deleting a player or team with graph relationships is rejected to preserve related data. Player statistics are copied from the graph; new MySQL statistics or changes do not automatically update Neo4j.
