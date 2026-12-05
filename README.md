# GameHub

GameHub er en League of Legends-app til Software Quality. Spring Boot serverer en HTML-frontend og et REST-API. MySQL gemmer spillere, hold, kampe og billetkøb.

## Kør lokalt

Brug JDK 21 og Docker Compose. Opret først en lokal konfiguration og vælg to lokale adgangskoder i filen.

```sh
cp .env.example .env
docker compose up -d
./mvnw spring-boot:run
```

[Spilleropslag](http://localhost:8080/) viser statistik for fx Frost. Opret en konto på [loginsiden](http://localhost:8080/login.html), og åbn [billetsalget](http://localhost:8080/tickets.html). [Swagger UI](http://localhost:8080/api-docs.html) viser MySQL-endpoints og henter CSRF-token til skrivekald.

## Billetsalg

En ny database indeholder en opvisningskamp 30 dage efter installationen. En billet koster 100 DKK, og en bruger kan købe højst fire billetter pr. kamp. Salget kræver en planlagt kamp med fremtidig start og en turnering med kendt venue-kapacitet. Hver kamp har sin egen beholdning. Køb registreres som demoordrer uden betaling.

Alle kan hente kommende kampe med `GET /api/mysql/tickets`. En indlogget bruger kan sende `POST /api/mysql/tickets/{matchId}` med antal (`quantity`) og et UUID (`requestId`). Et gentaget kald med samme reference og antal returnerer samme kvittering. Køb til samme kamp tager en rækkelås, så den sidste plads kun kan sælges én gang.

## Kode og test

- `SeriesResult.winner` afgør BO1/BO3/BO5 ud fra vinderne i rækkefølge. `MatchService` gemmer rettelser, kampstatus og statushistorik i samme transaktion.
- `WinRate.percent` beregner procent med to decimaler. Et hold uden relevante resultater har ingen win rate. `TournamentService` medtager også tilmeldte hold uden kampe i stillingen.
- `MembershipService` validerer medlemsperioder for spillere og trænere. En periode må begynde præcis, når den forrige slutter. `GameService` gemmer spillerstatistik per game.
- `TicketService.priceFor` kontrollerer antal, ledige pladser og grænsen pr. bruger og beregner prisen. Metoden kan kaldes direkte fra en unit-test i samme pakke.
- CitoAPI bruges fortsat til eksterne LoL-data under `/api/cito/lol/**`. Livekald kræver `CITO_API_KEY`; HTTP-klienten kan udskiftes til test.

Kør `./mvnw clean verify` med Docker startet for at bygge projektet og køre de eksisterende tests. Integrationstestene bruger deres egne MySQL-containere. Se [lokal opsætning](PROJECT_SETUP.md) og [seeddata](data/database/README.md).
