# GameHub MySQL-data til gruppen

De filer, der skal bruges til en ny database, ligger i `init/`:

- `01_gamehub_v7.sql` opretter databasen, tabellerne og procedurerne.
- `02a_populate_players_teams.sql` indsætter spillere, hold, coaches og deres tilknytninger.
- `02b_populate_matches_reference.sql` indsætter champions, items, patches, turneringer, matches og games.
- `02c_populate_game_statistics.sql` indsætter spillerstatistik og items brugt i games.

De tre populatorer indeholder det fælles datasæt med de samme id'er og relationer som den lokale database den 30. november 2026 og skal køres i rækkefølgen 02a, 02b, 02c.
- `03`–`07` opretter blandt andet triggers, statistikoversigt, views og lokale databasebrugere.

## Anbefalet: ny installation med Docker

Følg [projektets installationsvejledning](../../PROJECT_SETUP.md). Når gruppemedlemmet har hentet projektets ændringer, oprettet `.env` og starter `docker compose up -d` med et **nyt, tomt MySQL-volume**, kører Docker automatisk alle filerne i `init/` i den rigtige rækkefølge. Der skal ikke køres andre importfiler bagefter.

Docker kører kun disse filer ved første oprettelse af MySQL-volumen. En eksisterende database bliver ikke automatisk opdateret, og populatoren er ikke en migration: kør den ikke oven på eksisterende data. Tag backup af data, der skal beholdes, før en eksisterende database eventuelt erstattes.

## Manuel installation

På en MySQL-server uden en eksisterende `gameHub`-database kan filerne i `init/` køres én gang i nummerorden med samme bruger med de nødvendige rettigheder. `06_users_and_privileges.sql` opretter lokale demo-brugere og kræver administrative rettigheder. Filerne er beregnet til MySQL 8.0.16 eller nyere; projektets Docker-image bruger MySQL 9.5.

Datasættet indeholder både Cito-data og testdata. Holdmedlemskaber, visse games, patchtilknytninger og item-builds er delvis syntetiske. Itemnavne og id'er er fra Riot Data Dragon 16.23.1. Brugerkonti, adgangskoder og personlige AI-analyser er ikke med i populatoren. Statistikoversigten `player_statistics` er afledt og oprettes tom; database-eventen beregner den senere, hvis MySQLs event scheduler er aktiveret. Derfor er frontendens samlede spillerstatistik ikke nødvendigvis tilgængelig umiddelbart efter installation.

`archive/` indeholder de tidligere import- og testscript til historik. De skal ikke køres som led i denne installation.
