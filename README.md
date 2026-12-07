# GameHub

GameHub er en League of Legends-app til Software Quality. Spring Boot serverer en HTML-frontend og et REST-API. MySQL gemmer spillere, hold, kampe og tidligere billetordrer.

## Kør lokalt

Brug JDK 21 og Docker Compose. Opret først en lokal konfiguration og vælg to lokale adgangskoder i filen.

```sh
cp .env.example .env
docker compose up -d
./mvnw spring-boot:run
```

[Spilleropslag](http://localhost:8080/) viser statistik for fx Frost. Opret en konto på [loginsiden](http://localhost:8080/login.html), og åbn [billetsalget](http://localhost:8080/tickets.html). [Swagger UI](http://localhost:8080/api-docs.html) viser MySQL-endpoints og henter CSRF-token til skrivekald.

## Billetsalg

En ny database indeholder en opvisningskamp 30 dage efter installationen. En billet koster som standard 100 DKK, og en bruger kan vælge højst fire billetter pr. kamp. Salget kræver en planlagt kamp med fremtidig start og en turnering med kendt venue-kapacitet. Hver kamp har sin egen beholdning. Checkout viser en demobekræftelse uden betaling og uden at gemme en ny ordre.

Alle kan hente kommende kampe med `GET /api/mysql/tickets` og priser med `GET /api/mysql/currency/quote?currency=EUR&quantity=2`. Svaret indeholder kursdato, kurs og afrundede beløb som tekst. En indlogget bruger kan sende demo-checkout for flere kampe til `POST /api/mysql/tickets/checkout` med antal og UUID pr. kamp samt billetindehaver, valuta og de viste kurser og DKK-enhedspriser. Det eksisterende endpoint `POST /api/mysql/tickets/{matchId}` kan fortsat bruges til én kamp. Backend beregner totalen igen. Ændrer kursen eller prisen sig, returneres HTTP 409 med et nyt tilbud, som brugeren skal godkende.

## Kode og test

- `SeriesResult.winner` afgør BO1/BO3/BO5 ud fra vinderne i rækkefølge. `MatchService` gemmer rettelser, kampstatus og statushistorik i samme transaktion.
- `WinRate.percent` beregner procent med to decimaler. Et hold uden relevante resultater har ingen win rate. `TournamentService` medtager også tilmeldte hold uden kampe i stillingen.
- `MembershipService` validerer medlemsperioder for spillere og trænere. En periode må begynde præcis, når den forrige slutter. `GameService` gemmer spillerstatistik per game.
- `TicketService.priceFor` kontrollerer antal, ledige pladser og grænsen pr. bruger og beregner prisen. Metoden kan kaldes direkte fra en unit-test i samme pakke.
- CitoAPI bruges fortsat til eksterne LoL-data under `/api/cito/lol/**`. Livekald kræver `CITO_API_KEY`; HTTP-klienten kan udskiftes til test.

Kør `./mvnw clean verify` med Docker startet for at bygge projektet og køre de eksisterende tests. Integrationstestene bruger deres egne MySQL-containere. Se [lokal opsætning](PROJECT_SETUP.md) og [seeddata](data/database/README.md).

Billetkøb foregår via valg af antal, kurv og checkout. Kurven rummer én kamp ad gangen og gemmes i browseren. Checkout kræver navn, adresse og firecifret dansk postnummer. Oplysningerne vises i demobekræftelsen og gemmes ikke som en ny ordre. Se `PROJECT_SETUP.md` for opgradering af en eksisterende database.

## Currency and demo checkout

Ticket prices use DKK as their base. The currency selector displays DKK, EUR, USD, GBP, SEK or NOK using ECB reference rates from the public Frankfurter API. Rates are cached in memory for one hour. If the API is unavailable, the last cached rates remain available with their rate date; after a restart without a cached rate, prices fall back to DKK.

Checkout is a school demonstration. No payment is made and no new ticket order is saved, so a demo checkout does not reduce availability. Existing orders continue to count towards availability. `TICKET_PRICE_DKK`, `CURRENCY_API_URL` and `CURRENCY_CACHE_DURATION` can be set in `.env`.
