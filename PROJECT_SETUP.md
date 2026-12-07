# Lokal opsætning

GameHub bruger Java 21, Maven Wrapper og Docker Compose. Backend serverer også frontenden. Standardportene er 8080 til appen og 3307 til MySQL på localhost.

## Første opstart

1. Kopiér `.env.example` til `.env` (PowerShell: `Copy-Item .env.example .env`). Sæt `MYSQL_ROOT_PASSWORD` og `MYSQL_APP_PASSWORD` til forskellige lokale adgangskoder.
2. Kør `docker compose up -d`. Følg opstarten med `docker compose logs -f gamehub_db`. Vent på, at MySQL har afsluttet initialiseringen af tabeller, appkonto og demodata.
3. Start `./mvnw spring-boot:run` eller `.\mvnw.cmd spring-boot:run` på Windows. Åbn [GameHub](http://localhost:8080/), og søg efter Frost. På [billetsiden](http://localhost:8080/tickets.html) vises tre kommende opvisningskampe.
4. Registrér en bruger via [Sign in](http://localhost:8080/login.html). Efter login kan brugeren gennemføre et demo-checkout. Administrative ændringer af hold og kampe kræver rollen `ADMIN`. En databaseadministrator kan tildele rollen til en konkret registreret demobruger i `app_users`. Nye brugere får `USER`.
5. Til eksterne LoL-opslag sæt `CITO_API_KEY` og genstart appen. Swagger til MySQL findes på [/api-docs.html](http://localhost:8080/api-docs.html).

## Genstart og tidligere databaser

`docker compose stop` stopper MySQL og bevarer data. `docker compose up -d` starter igen. Init-scripts køres kun, når datamappen er tom.

Hvis du har databaseopgavens data, kan du starte denne version i en separat Compose-instans. Vælg en ledig `MYSQL_PORT` i `.env`, fx 3317, og kør `docker compose -p gamehub_soft_demo up -d`. Brug samme projektnavn til efterfølgende Compose-kommandoer. Den nye instans får sit eget volume og demodata. Et gammelt skema mangler billettabellen og kan stadig have triggeren, som ville skrive dobbelt historik sammen med Java-koden.

## Build og backup

Kør `./mvnw clean verify` (Windows: `.\mvnw.cmd clean verify`). Integrationstestene bruger MySQL Testcontainers med egne data.

`scripts/backup-mysql.sh` tager en backup af Compose-databasen. `scripts/verify-backup.sh` kontrollerer gendannelse i en midlertidig container. Hvis du har valgt et andet Compose-projektnavn, sæt `COMPOSE_PROJECT_NAME` til det samme ved backup.

## Eksisterende database og billetcheckout

En database, der blev oprettet før checkout-flowet, skal opgraderes én gang med `data/database/migrations/09_add_ticket_holder.sql` af en databaseadministrator, før den nye backend startes. Tag en backup først. Scriptet ændrer den eksisterende tabel og bevarer tidligere ordrer. Nye databaser får kolonnerne via init-scripts automatisk. Kør ikke opgraderingsscriptet på en ny database, hvor kolonnerne allerede findes.

Billetkurven gemmes i den aktuelle browser. Den kan indeholde flere kampe med op til fire billetter pr. kamp, og demo-checkout gemmer ingen ordre og reducerer ikke ledige pladser. Der bruges danske postnumre med fire cifre. Navn og adresse vises i bekræftelsen.


For at tilføje de to ekstra opvisningskampe til en eksisterende Compose-database kan du køre:

```sh
docker compose exec -T gamehub_db sh -c 'exec mysql -u root -p"$MYSQL_ROOT_PASSWORD" gameHub' < data/database/migrations/10_add_ticket_matches.sql
```

Scriptet kan køres igen uden at oprette kampene flere gange. Nye databaser får dem automatisk ved første opstart.

For at bruge forskellige venues i en eksisterende database, kør også:

```sh
docker compose exec -T gamehub_db sh -c 'exec mysql -u root -p"$MYSQL_ROOT_PASSWORD" gameHub' < data/database/migrations/11_ticket_venues.sql
```

Demoarenaen har otte pladser, så lav tilgængelighed kan vises uden fiktive ordrer.
