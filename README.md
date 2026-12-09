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

Alle kan hente kommende kampe med `GET /api/mysql/tickets/offers` og priser med `GET /api/mysql/currency/quote?currency=EUR&quantity=2`. Svaret indeholder kursdato, kurs og afrundede beløb som tekst. En indlogget bruger kan sende demo-checkout for flere kampe til `POST /api/mysql/tickets/checkout` med antal og UUID pr. kamp samt billetindehaver, valuta og de viste kurser og DKK-enhedspriser. Backend beregner totalen igen. Ændrer kursen eller prisen sig, returneres HTTP 409 med et nyt tilbud, som brugeren skal godkende.

## Kode og test

- `MembershipService` opretter nye spillere-medlemsperioder med starttidspunktet. `GameService` henter spillerstatistik og items per game.
- `TicketService.checkout` kontrollerer kurvens indhold, antal, ledige pladser og de viste kurser, før den bygger demobekræftelsen.

Kør `./mvnw clean verify` med Docker startet for at bygge projektet og køre de eksisterende tests. Integrationstestene bruger deres egne MySQL-containere. Se [lokal opsætning](PROJECT_SETUP.md) og [seeddata](data/database/README.md).

Billetkøb foregår via valg af antal, kurv og checkout. Kurven rummer én kamp ad gangen og gemmes i browseren. Checkout kræver navn, adresse og firecifret dansk postnummer. Oplysningerne vises i demobekræftelsen og gemmes ikke som en ny ordre. Se `PROJECT_SETUP.md` for opgradering af en eksisterende database.

## Currency and demo checkout

Ticket prices use DKK as their base. The currency selector displays DKK, EUR, USD, GBP, SEK or NOK using ECB reference rates from the public Frankfurter API. Rates are cached in memory for one hour. If the API is unavailable, the last cached rates remain available with their rate date; after a restart without a cached rate, prices fall back to DKK.

Checkout is a school demonstration. No payment is made and no new ticket order is saved, so a demo checkout does not reduce availability. `TICKET_PRICE_DKK`, `CURRENCY_API_URL` and `CURRENCY_CACHE_DURATION` can be set in `.env`.

## E2E-test med Playwright

GameHub bruger Playwrights Java-API til end-to-end-tests (E2E). Playwright bruges til at automatisere en browser og teste applikationen gennem brugergrænsefladen.

### Forudsætninger

- JDK 21.
- Projektets Maven Wrapper (`mvnw.cmd`).
- Playwright Java-dependency i `pom.xml`.
- Docker Desktop installeret og startet, da integrationstests og E2E-tests bruger MySQL via Testcontainers.

### Installation af Chromium

Playwright kræver en separat browserinstallation. Chromium skal installeres lokalt på hver udviklers computer.

Åbn terminalen i projektets rodmappe, hvor `pom.xml` ligger, og kør:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd -D exec.classpathScope=test exec:java -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

**macOS/Linux:**

```bash
./mvnw -D exec.classpathScope=test exec:java -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

Chromium behøver normalt kun at blive installeret én gang pr. computer. Hvis Playwright-versionen i `pom.xml` ændres, skal browseren muligvis installeres igen.


### Kør alle tests

**Windows:**

```powershell
.\mvnw.cmd test
```

**macOS/Linux:**

```bash
./mvnw test
```