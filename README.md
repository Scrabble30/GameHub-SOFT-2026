# GameHub

GameHub is a League of Legends esports statistics backend built with Spring Boot. The same domain is implemented three times, using MySQL (relational), MongoDB (document) and Neo4j (graph), and each solution exposes its own REST API. A one-time migrator copies the seeded MySQL data into MongoDB and Neo4j. The application also serves a small web frontend for manual testing.

## Quick start

Requirements: JDK 21 and Docker with Compose. The quick start below seeds MySQL only. MongoDB and Neo4j start empty and must be populated by running the migrator, as described in [Data and migration](#data-and-migration).

```bash
cp .env.example .env      # set the MySQL root password and MongoDB password
docker compose up -d
./mvnw spring-boot:run
```

- Application: <http://localhost:8080/>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Neo4j Browser: <http://localhost:7474/> (user `neo4j`, password `gamehub-local-demo` by default)

MySQL is created and seeded from `data/database/init` the first time its container starts. For a step-by-step walkthrough, including Windows commands, see [PROJECT_SETUP.md](PROJECT_SETUP.md).

## Repository structure

```text
data/database/init/                 SQL schema, seed data, triggers, events, views, users
src/main/java/com/gamehub/
  controller/{jpa,document,graph}/  REST endpoints for each database
  service/{jpa,document,graph}/     business logic
  repository/{jpa,document,graph}/  Spring Data repositories and Cypher queries
  entity/{jpa,document}/            JPA entities and MongoDB documents
  dto/, mapper/, specification/     API models, mapping and JPA filters
  migrationlogic/                   one-time MySQL -> MongoDB / Neo4j migration
  security/, exception/, enums/     Spring Security, error handling and shared enums
  ai_integration/                   optional Ollama AI coach
src/main/resources/static/          frontend
scripts/                            backup, restore verification and reset scripts
```

## API overview

| Base path | Solution |
| --- | --- |
| `/api/mysql/**` | MySQL |
| `/api/mongodb/**` | MongoDB |
| `/api/neo4j/**` | Neo4j |
| `/api/auth/**` | Login and session |
| `/ai/**` | AI coach (optional) |
| `/api/cito/**` | CitoAPI passthrough (optional) |

Swagger documents the three database APIs. CRUD endpoints support pagination, filtering and sorting. See Swagger for the exact routes and parameters.

## Database users

`data/database/init/06_users_and_privileges.sql` creates four MySQL accounts:

| Account | Privileges |
| --- | --- |
| `gamehub_app` | SELECT, INSERT, UPDATE, DELETE and EXECUTE on `gameHub`. Used by the backend. |
| `gamehub_admin` | ALL PRIVILEGES on `gameHub`. |
| `gamehub_readonly` | SELECT on every table and view. |
| `gamehub_restricted` | SELECT on domain tables and views, but not on the sensitive columns of `app_users`. |

The backend connects as `gamehub_app`. `root` is only used for maintenance. Neo4j uses the `neo4j` user with `NEO4J_PASSWORD` (default `gamehub-local-demo`), and MongoDB uses `MONGO_ROOT_USERNAME` and `MONGO_ROOT_PASSWORD`.

## Data and migration

MySQL is the source system and is seeded by the initialization scripts. MongoDB and Neo4j are filled by a one-time migration. There are no separate seed scripts for MongoDB or Neo4j: the migrator is the data-loading step for both. It is not continuous synchronization: rerunning overwrites documents and nodes by ID, but rows deleted from MySQL are not removed from the targets.

Run both migrations from one consistent MySQL snapshot:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.main-class=com.gamehub.GameHubApplication" \
  "-Dspring-boot.run.profiles=migrate-mongo,migrate-neo4j"
```

Wait for both migrations to finish. The MongoDB migration writes the collections `players`, `teams`, `coaches`, `venues`, `patches`, `items`, `champions`, `tournaments`, `matches`, `users` and `player_ai_analysis`.

Verify the result:

```bash
docker compose exec mongodb mongosh gamehub_documents --username admin \
  --authenticationDatabase admin --eval "db.players.countDocuments({})" --password
```

Replace `players` with any collection listed above.

## Tests

```bash
./mvnw test
```

The MySQL repository and service tests use Testcontainers and create their own data. `MongoPartialMigrationIntegrationTests` runs only when `MIGRATION_TEST_MONGODB_URI` is set:

```bash
MIGRATION_TEST_MONGODB_URI='<MongoDB URI>' \
  ./mvnw -Dtest=MongoPartialMigrationIntegrationTests test
```

## Optional integrations

### CitoAPI

`/api/cito/lol/**` is a passthrough to CitoAPI. It forwards requests and does not store any data. Set `CITO_API_KEY` in `.env` to use it.

### AI coach

The AI coach uses a local Ollama model and is disabled by default (`AI_ENABLED=false`).

1. Install Ollama and pull a model, for example `ollama pull qwen3:8b`.
2. Set `AI_ENABLED=true`, `OLLAMA_BASE_URL=http://localhost:11434` and `OLLAMA_MODEL=qwen3:8b` in `.env`.
3. Start the application and use `/ai/chat` or the frontend. Saved analyses are available at `/ai/players/{playerId}/teams/{teamId}/analysis`.

If the model returns empty responses, set `OLLAMA_THINK=false`.

## Backup and restore

```bash
bash scripts/backup-mysql.sh
bash scripts/verify-backup.sh
```

## Documentation

- [PROJECT_SETUP.md](PROJECT_SETUP.md) - full local setup walkthrough
- `doc/diagrams - files/` - diagrams used in the report
- `src/main/java/com/gamehub/ai_integration/ai-integration.md` - AI integration notes
