# MySQL-data

Docker kører filerne i [init/](init/) i navneorden ved første opstart på et tomt volume. Se [lokal opsætning](../../PROJECT_SETUP.md) for adgangskoder, porte og brug af en separat instans.

| Filgruppe | Indhold |
| --- | --- |
| 01 og 02a–02c | Skema, spillere, hold, kampe og individuelle game-statistikker. |
| 03 og 04 | Tabeller til statushistorik og spillerstatistik. Spring Boot registrerer historik ved en statusændring. |
| 04a | Et fast øjebliksbillede af de 660 spilleres seedede resultater, inklusive spillere uden afsluttede kampe. Frost har 3 games, 2 sejre og 66,67 % win rate. |
| 05 og 06 | Views samt appkontoens læse- og skriverettigheder. |
| 07 og 08 | Billetordrer og en opvisningskamp 30 dage efter oprettelsen. |

Spillersidens sejre og nederlag viser det seedede øjebliksbillede. Combat-tallene læses fra game-statistikkerne. Holdenes win rates og turneringsstillingen beregnes ud fra de relevante resultater i Java.

[Data og relationer](DATA_OG_RELATIONER.md) beskriver de oprindelige kilder og de syntetiske data. Filerne i `archive/` er historiske importer. De to SQL-forespørgsler under `test_queries/` kan bruges til at undersøge det aktuelle skema og ugyldige kampresultater.
