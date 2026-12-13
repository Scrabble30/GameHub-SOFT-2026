# GameHub

GameHub is a League of Legends app for Software Quality. Spring Boot serves an HTML frontend and a REST API. MySQL stores players, teams, matches, and previous ticket orders.

## Run locally

Use JDK 21 and Docker Compose. First, create a local configuration and choose two local passwords in the file.

```sh
cp .env.example .env
docker compose up -d
./mvnw spring-boot:run
```

[Player lookup](http://localhost:8080/) displays statistics for players such as Frost. Create an account on the [login page](http://localhost:8080/login.html), and open [ticket sales](http://localhost:8080/tickets.html). [Swagger UI](http://localhost:8080/api-docs.html) displays the MySQL endpoints and fetches a CSRF token for write requests.

## Ticket sales

A new database contains an exhibition match scheduled 30 days after installation. A ticket costs 100 DKK by default, and a user can select up to four tickets per match. Ticket sales require a scheduled match with a future start time and a tournament with a known venue capacity. Each match has its own ticket inventory. Checkout displays a demo confirmation without taking payment or saving a new order.

Anyone can retrieve upcoming matches with `GET /api/mysql/tickets/offers` and prices with `GET /api/mysql/currency/quote?currency=EUR&quantity=2`. The response contains the exchange rate date, rate, and rounded amounts as text. A logged-in user can submit a demo checkout for multiple matches to `POST /api/mysql/tickets/checkout`, providing the quantity and UUID for each match, the ticket holder, currency, and displayed exchange rates and DKK unit prices. The backend recalculates the total. If the exchange rate or price changes, it returns HTTP 409 with a new quote for the user to approve.

## Code and tests

- `MembershipService` creates player membership periods with a start time. `GameService` retrieves player statistics and items per game.
- `TicketService.checkout` checks the cart contents, quantities, available seats, and displayed exchange rates before building the demo confirmation.

Run `./mvnw clean verify` with Docker running to build the project and run the existing tests. The integration tests use their own MySQL containers. See [local setup](PROJECT_SETUP.md) and [seed data](data/database/README.md).

The ticket purchase flow consists of selecting a quantity, using the cart, and checking out. The cart holds one match at a time and is stored in the browser. Checkout requires a name, address, and four-digit Danish postal code. The details are displayed in the demo confirmation and are not saved as a new order. See `PROJECT_SETUP.md` for instructions on upgrading an existing database.

## Currency and demo checkout

Ticket prices use DKK as their base. The currency selector displays DKK, EUR, USD, GBP, SEK or NOK using ECB reference rates from the public Frankfurter API. Rates are cached in memory for one hour. If the API is unavailable, the last cached rates remain available with their rate date; after a restart without a cached rate, prices fall back to DKK.

Checkout is a school demonstration. No payment is made and no new ticket order is saved, so a demo checkout does not reduce availability. `TICKET_PRICE_DKK`, `CURRENCY_API_URL` and `CURRENCY_CACHE_DURATION` can be set in `.env`.

## E2E tests with Playwright

GameHub uses Playwright's Java API for end-to-end (E2E) tests. Playwright automates a browser to test the application through its user interface.

### Prerequisites

- JDK 21.
- The project's Maven Wrapper (`mvnw.cmd`).
- The Playwright Java dependency in `pom.xml`.
- Docker Desktop installed and running, as integration and E2E tests use MySQL through Testcontainers.

### Install Chromium

Playwright requires a separate browser installation. Chromium must be installed locally on each developer's computer.

Open a terminal in the project root, where `pom.xml` is located, and run:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd -D exec.classpathScope=test exec:java -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

**macOS/Linux:**

```bash
./mvnw -D exec.classpathScope=test exec:java -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

Chromium normally only needs to be installed once per computer. If the Playwright version in `pom.xml` changes, the browser may need to be installed again.


### Run all tests

**Windows:**

```powershell
.\mvnw.cmd test
```

**macOS/Linux:**

```bash
./mvnw test
```
