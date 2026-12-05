# GameHub: overblik over oprydning til Software Quality

Dette dokument er et **forslag til gennemgang**, ikke en godkendelse af at ændre eller slette projektkode. Det tager udgangspunkt i den lokale branch `Demo_code_clean` og den kode, der fandtes ved analysen. Ingen af ændringerne nedenfor er udført.

Målet er en League of Legends-statistikapplikation med frontend, Spring Boot-backend, MySQL, et eksternt API, registrering/login/logout og enkel forretningslogik i Java, der kan unit-testes. Gruppen overvejer billetsalg eller salg af tøj som fremtidig funktionalitet.

## Hovedvalg

**Behold MySQL som den ene database.** MySQL er allerede kildesystem for dataene, og både frontendens spilleropslag, konti og flere eksisterende funktioner bruger den. MongoDB og Neo4j indeholder parallelle implementeringer af store dele af samme domæne og får deres data fra MySQL via en migrering. At beholde alle tre ville give flere opsætninger, afhængigheder og testscenarier, uden at det er nødvendigt for kursuskravene.

## Det foreslår jeg at beholde

| Del | Hvorfor |
| --- | --- |
| Spring Boot, Maven og Java 21 | Giver backend, API, dependency injection og eksisterende muligheder for test. |
| MySQL, JPA, domænemodellen og relevante SQL-seeddata | Understøtter de eksisterende spillere, hold, kampe, turneringer, statistik og brugerkonti. |
| Frontend i `src/main/resources/static/` | Der findes allerede spilleropslag, login, oprettelse og logout, som kalder backend. |
| MySQL-API'et under `/api/mysql/**` | Indeholder allerede domænefunktioner, som kan bruges til API-, integrations- og UI-test. |
| Swagger/OpenAPI til MySQL | Behold Springdoc-afhængigheden, `OpenApiConfig`, Swagger UI og dokumentationen af `/api/mysql/**`. Fjern kun MongoDB-/Neo4j-referencerne. |
| Registrering, login og logout under `/api/auth/**` | Flowet findes allerede og bruger e-mail/password og HTTP-session. BCrypt og CSRF-beskyttelse bør bevares. |
| `USER`- og `ADMIN`-roller som udgangspunkt | De nuværende rettigheder bruger dem. Om de skal forenkles, kræver et bevidst valg, så administratorfunktioner stadig kan testes. |
| CitoAPI-integrationen indtil videre | Gruppen har endnu ikke valgt det eksterne API. CitoAPI beholdes midlertidigt, mens et valuta-API undersøges; det er ikke besluttet, at CitoAPI skal være den endelige løsning. |
| Almindelig holdstatistik i `TeamStatisticsController` og `TeamStatisticsService` | Beregningerne er relevante for domænet og kan testes, selv hvis AI-coachen fjernes. Klasserne bør flyttes ud af `ai_integration`. |
| Fælles DTO'er, mappers, specifikationer og fejlhåndtering | MySQL-API'et afhænger af dem. At en klasse også bruges af MongoDB eller Neo4j gør den ikke overflødig. |
| MySQL- og auth-tests samt relevante SQL-tests | De giver et udgangspunkt for at kontrollere eksisterende adfærd. Tests, der kalder procedurer eller funktioner, erstattes eller omskrives til Java-tests, inden SQL-objekterne fjernes. |
| Maven wrapper, Dockerfile, Compose med MySQL og opdateret dokumentation | Gør projektet muligt at bygge og starte for gruppen. |

## Det foreslår jeg at fjerne

### MongoDB og Neo4j

**Hvorfor:** Begge er ekstra databaser med deres egne versioner af API, datalager og testopsætning. MySQL dækker allerede behovet for én database. Fjernelse vil reducere antal nødvendige services og gøre lokale tests og CI lettere at sætte op.

Følgende områder er knyttet til de to databaseimplementeringer:

- `src/main/java/com/gamehub/controller/document/` og `controller/graph/`
- `src/main/java/com/gamehub/service/document/` og `service/graph/`
- `src/main/java/com/gamehub/repository/document/` og `repository/graph/`
- `src/main/java/com/gamehub/entity/document/`
- MongoDB- og Neo4j-afhængigheder og tilhørende testafhængigheder i `pom.xml` samt den ekstra Neo4j-source-konfiguration.
- MongoDB- og Neo4j-services og deres volume-definitioner i `docker-compose.yml`.
- Databaseindstillinger og migreringsprofiler i `application.properties`, MongoDB-variabler i `.env.example` samt de relevante regler i `SecurityConfig`. I Swagger-konfigurationen fjernes kun MongoDB-/Neo4j-stier; MySQL-dokumentationen, Springdoc og Swagger UI bevares.
- `src/test/java/com/gamehub/repository/document/`, `repository/graph/`, `service/document/`, `graph/` og de MongoDB-/Neo4j-specifikke testkonfigurationer.
- `scripts/clear-mongo.sh`, `scripts/clear-neo4j.sh` og `scripts/clear-mongo-and-neo4j.sh`.
- MongoDB-/Neo4j-specifik dokumentation i `doc/mongodb/` og `doc/neo4j/` samt tilhørende afsnit i README og setup-guiden. Historiske diagrammer bør gennemgås enkeltvis, før de eventuelt fjernes.

Fjernelse af Compose-definitioner sletter ikke automatisk eksisterende Docker-volumes. Ingen data eller volumes skal slettes uden særskilt aftale.

### Migrering mellem databaser

**Hvorfor:** Migreringen har til formål at kopiere MySQL-data til MongoDB og Neo4j. Når de to databaser ikke længere indgår i applikationen, er kopiering, mappere og rydningsfunktioner til dem ikke nødvendige.

- `src/main/java/com/gamehub/migrationlogic/` og `src/test/java/com/gamehub/migrationlogic/`.
- Migreringsprofilerne i `application.properties` og migreringsvejledningen i `README.md`, `PROJECT_SETUP.md` og `doc/migration-section-5.md`.
- `scripts/test-mysql-backup.sh` bruger i dag `BackupSnapshotManifest` fra migreringspakken. Før den klasse fjernes, skal scriptet enten tilpasses til en selvstændig MySQL-løsning eller udgå efter en konkret vurdering. De øvrige MySQL-backupscripts kan bevares, hvis gruppen ønsker dem.

### AI-coachen

**Hvorfor:** Ollama, modelopsætning og genererede svar øger antallet af afhængigheder og gør resultater mindre forudsigelige. AI er ikke et af de seks krav. Valget af ekstern API-integration afklares separat.

Jeg foreslår at fjerne:

- `PlayerAnalysisController`, `PlayerAnalysisRepository`, `PlayerAnalysisService`, `PlayerChatController` og `PlayerChatService` i `src/main/java/com/gamehub/ai_integration/`.
- `PlayerAiAnalysis` og `PlayerAiAnalysisId` i `entity/jpa/`, hvis lagring af AI-analyser udgår.
- Promptfilerne i `src/main/resources/ai/`, `src/main/resources/static/js/ai-chat.js` og AI-chatdelen af `static/index.html` og `static/css/style.css`.
- Spring AI/Ollama-afhængigheden og BOM i `pom.xml`, AI-indstillinger i `application.properties` og `.env.example` samt AI-afsnit i dokumentationen.
- `data/database/init/07_player_ai_analysis.sql` og `08_populate_player_ai_analysis.sql`, når JPA-referencerne er fjernet. Eksisterende data i en allerede oprettet database håndteres særskilt; ændrede init-filer opdaterer ikke et eksisterende Docker-volume automatisk.

**Behold** `TeamStatisticsController` og `TeamStatisticsService`, som ligger i AI-pakken, men også giver almindelig holdstatistik. Flyt eventuelle relevante win-rate-beregninger til enkel Java-kode, og omskriv tests, der kalder SQL-funktionerne.

### Statistik-event

**Aftalt retning:** Fjern den daglige `ev_refresh_player_statistics` i `data/database/init/04_events.sql`. Behold selve `player_statistics`-tabellen, dens JPA-klasser og statistikendpointet. Tilføj i stedet standarddata til tabellen som del af MySQL-initialiseringen, efter at de spillere og kampdata, statistikken bygger på, er indlæst.

Seeddata skal svare til de eksisterende data og beregningsregler, herunder kun gennemførte kampe og håndtering af spillere uden kampe. Brug konkrete, kontrollerede seedværdier; fremtidige beregninger af forretningsregler hører til i Java. Planen skal verificere konkrete tal og at frontendens opslag virker umiddelbart efter en **ny** databaseinitialisering. Navngiv seedscriptet, så det først køres efter tabellens oprettelse og de øvrige nødvendige seeddata. `MySqlTestConfiguration` udelader i dag `*populate*`-filer, fordi testene opretter deres egne data; bevar dette princip eller tilpas testkonfigurationen bevidst.

**Konsekvens:** Standarddata giver et øjebliksbillede. Uden event eller anden opdatering bliver statistikken ikke automatisk opdateret, når kampdata ændres. Om der senere skal beregnes live eller ske anden opdatering, er et separat valg. Docker MySQL kører normalt kun init-scripts ved første oprettelse af databasen; eksisterende volumes skal håndteres med en særskilt, aftalt fremgangsmåde uden at slette data.

## Det, der bør forenkles med omtanke

| Område | Anbefaling og afhængigheder |
| --- | --- |
| Auth | Behold eksisterende e-mail/password og session, medmindre gruppen specifikt ønsker separate brugernavne. Fjern de ekstra Neo4j-auth-endpoints. Tests skal håndtere sessionscookie og CSRF-token. |
| Administration | Registrering opretter `USER`, mens flere funktioner kræver `ADMIN`. Aftal og dokumentér en enkel måde at oprette en administrator til test på, før roller ændres. |
| Eksternt API | Behold CitoAPI midlertidigt. Et valuta-API er en mulig erstatning, hvis gruppen vælger køb/salg som funktion. Valg af udbyder, udskiftning og eventuel fjernelse af CitoAPI kræver en senere beslutning. Det endelige API bør kunne mockes, så tests ikke afhænger af live netværk. |
| Stored procedures og functions | Flyt samtlige nuværende procedurers og funktioners regler og beregninger til enkel Java/Spring-kode. Fjern SQL-definitioner og kald, når adfærden er erstattet og testet. Se kortlægningen nedenfor. |
| Trigger | Flyt også statushistorik til Java, så logikken samles i Spring Boot. Registrér ændringer i samme transaktion som kampens statusændring. Direkte SQL-opdateringer vil herefter ikke automatisk generere historik; det er en bevidst forskel, som skal dokumenteres. |
| Views | De to views kan vurderes som kandidater til fjernelse, hvis de ikke længere er nødvendige for rapportering, rettigheder eller tests. |
| Databasebrugere | Backend bruger `gamehub_app`; init-scriptet opretter desuden admin-, readonly- og restricted-databasebrugere. De ekstra konti kan forenkles, hvis gruppen ikke skal teste dem. Bevar en særskilt appkonto frem for at gøre root til almindelig appbruger. |
| Dokumentation | Opdatér README, setup-guide, `.env.example`, API-oversigt og eventuelt diagrammer, så de svarer til den løsning, der faktisk bliver godkendt. |

## Flyt databasefunktionaliteten til enkel Java-kode

De nuværende fem procedures og to functions indeholder forretningsregler, som skal videreføres i Spring Boot og kunne testes med unit-tests. Oversigten nedenfor er et forslag til placering; vælg eksisterende klasser, når det giver en enklere løsning, og tilføj kun nye klasser, hvor de giver mening.

| SQL-objekt | Forslag til Java og adfærd, der skal bevares |
| --- | --- |
| `sp_save_team_membership` | En enkel service for spillermedlemskab: opret eller opdatér samme periode; slutdato skal være efter startdato; perioder for samme spiller/hold må ikke overlappe, men må røre hinanden. Medlemskab af forskellige hold samtidig er tilladt af den nuværende regel. |
| `sp_save_coach_membership` | Tilsvarende regler for trænerens medlemsperiode. Brug en lille fælles datointervalmetode, hvis det forenkler koden. |
| `sp_record_game_result` | Flyt til `MatchService` og eventuelt en lille resultatberegner. Bevar BO1/BO3/BO5, gyldig vinder og datoer, fortløbende games, rettelse af et eksisterende resultat, afvisning af games efter afgørelsen samt opdatering af kampens status og vinder. |
| `sp_save_player_game_stats` | En enkel metode til at oprette/opdatere spillerens statistik for et game. Kontrollér, at holdet deltager, og at kills/deaths/assists er ikke-negative. Den eksisterende regel kræver ikke et medlemskab og tillader indskiftere. |
| `sp_get_tournament_standings` | Beregn turneringens stilling i Java ud fra registrerede hold og gennemførte kampe. Medtag hold uden kampe, behold nuværende rækkefølge og håndtering af manglende win rate. Erstat kaldet i `TournamentService`. |
| `fn_team_match_win_rate` | En lille procentberegner og serviceopslag for gennemførte kampe; ikke-eksisterende hold giver fejl, og ingen relevante kampe giver `null` som i dag. |
| `fn_team_game_win_rate` | Tilsvarende for afsluttede games i igangværende eller gennemførte kampe; aflyste kampe udelades. Intet grundlag giver `null` som i dag. |

Brug Spring Data JPA-repositories til datatilgang, Spring `@Transactional` til samlede ændringer og rollback samt JPA-låsning, hvor den eksisterende SQL bruger `FOR UPDATE`. Brug Java `BigDecimal` og tydelig afrunding til procenter og senere priser, samt Jakarta Bean Validation, når det passer til input. Behold relevante databaseconstraints og fremmednøgler til dataintegritet; de er ikke stored procedures eller functions. Forretningsregler skal være enkle, læsbare og placeret i Java frem for fordelt i nye databasefunktioner.

Før `trg_matches_status_history` fjernes, skal alle statusændringer gennem applikationen registrere gammel og ny status i `match_status_history` inden for samme transaktion. Her ophører automatisk historik for ændringer direkte i databasen. Dokumentér forskellen.

Flyt én sammenhængende funktion ad gangen: skriv Java-tests for både normale tilfælde og grænser, erstat eksisterende kald, og fjern først derefter den tilsvarende SQL-definition. De eksisterende SQL-scripts under `data/database/test_queries/` kalder flere af funktionerne; omskriv deres relevante scenarier til Java- og integrationstests og fjern eller tilpas de forældede kald. Unit-tests giver hurtig feedback på reglerne, mens MySQL-integrationstests fortsat skal verificere persistens, rollback og samtidige opdateringer. Nye endpoints er ikke automatisk nødvendige for funktioner, der i dag kun bruges direkte via SQL; de relevante Java-services kan testes direkte.

## Mulig ny business logic — endnu ikke valgt

Disse ideer er til senere prioritering og godkendelse; de indgår ikke som implementeringsbeslutninger i oprydningen.

### Billetter til kampe

**Min anbefaling af de to købsideer er et enkelt billetsalg.** `Venue` har allerede et valgfrit `capacity`-felt, en turnering kan have et valgfrit venue, og en kamp hører til en turnering. I kan derfor tage udgangspunkt i den eksisterende domænemodel. Det skal afklares, om en kamp bruger turneringens venue, og hvad der sker, hvis venue eller kapacitet mangler. Billetkøb og pris findes ikke i dag og skal stadig tilføjes.

Mulige regler omfatter login før køb, positivt antal, maksimalt antal pr. bruger, at ledig kapacitet ikke må overskrides, samt priser og håndtering af udsolgte kampe. Grænserne skal vælges af gruppen. Det giver gode cases til grænseværdier, ækvivalensklasser og branch-tests. Integrationstests bør også kontrollere samtidige køb, så de sidste pladser ikke sælges flere gange.

### Tøj eller merchandise

En mulig butik kan have produkter, størrelser, priser, lager og køb knyttet til en indlogget bruger. Regler for gyldige størrelser, positivt antal, udsolgte varer og lager ved samtidige køb giver konkrete testcases. Tabellen `items` beskriver eksisterende League of Legends-spilitems; merchandise er en ny domænefunktion og bør ikke automatisk antages at bruge den tabel. En fuld butik med flere produkter og størrelser har derfor typisk flere nye begreber end et enkelt billetkøb. Et meget enkelt produktsalg kan dog være lige så let; begge løsninger kræver nye tabeller og sikker håndtering af samtidige køb.

### Andre enkle domæneidéer

| Idé | Mulige regler og testværdi | Placering og størrelse |
| --- | --- | --- |
| Spillerstatistik | Beregn KDA og win rate; fastlæg resultat ved 0 deaths eller 0 kampe og kontrollér afrunding. Gode grænse- og parametriserede tests. | En lille beregner brugt af statistikservice; lav kompleksitet. |
| Turneringstilmelding | Udbyg eksisterende regler for dobbelt tilmelding med fx tilmeldingsfrist eller et valgt maksimum for hold. Test præcis på grænsen og efter fristen. | `TournamentService` og eventuelle felter; lav til mellem kompleksitet. |
| Kampforudsigelse | Lad en indlogget bruger vælge vinder før kampstart. Afvis deltagere uden for kampen og forudsigelser efter fristen. Test præcis ved starttidspunktet. | Ny prediction-service og tabel; mellem kompleksitet. |
| Favoritter | Lad brugere gemme favorithold eller -spillere; afvis dubletter og eventuelt flere end en aftalt grænse. Test 0, grænse og grænse + 1. | Lille service, repository og relation til bruger; lav til mellem kompleksitet. |

Forudsigelse og favoritter er forslag, ikke eksisterende funktioner. Vælg konkrete regler sammen før implementering. Spillerstatistik og turneringstilmelding kræver færre nye begreber end en butik og passer direkte til appens nuværende formål.

### Muligt valuta-API

Et valuta-API kunne understøtte prisvisning eller prisberegning i forskellige valutaer for billetter eller merchandise. Fastlæg først grundvaluta, afrunding, tilladte valutaer, tidspunkt for valutakurs og adfærd ved fejl eller manglende kurs. En injicerbar klient gør det muligt at teste kurser, ugyldige svar og utilgængelighed uden et live API. Udbyder og kriterier, herunder adgang, nøgle og begrænsninger, er endnu ikke valgt eller verificeret.

Indtil gruppen vælger en løsning, beholdes CitoAPI. Hvis det erstattes, skal det nye API være integreret og testet, før CitoAPI fjernes, så kravet om ekstern API-forbindelse fortsat er dækket.

## Forventede kodeklasser efter oprydning

Dette er den **foreløbige slutliste for de eksisterende produktions-Javafiler** efter den beskrevne oprydning. Den er bevidst konservativ: fælles DTO'er og MySQL-domæneklasser bevares, selv om nogle senere kan vise sig at kunne forenkles. `TeamStatisticsController` og `TeamStatisticsService` foreslås flyttet til henholdsvis `controller/jpa/` og `service/jpa/`; det er foreslåede placeringer, ikke nuværende stier. `CitoAPIController` og `CitoAPIService` er med, fordi API-valget er uafklaret; de kan senere blive erstattet. Der kan tilføjes små Java-services og beregningsklasser til den flyttede SQL-logik, hvis de giver en enklere løsning; navne og antal er ikke fastlagt. Mulig billet-, merchandise- eller valutalogik vil kræve yderligere klasser, som ikke er besluttet endnu. Java records, interfaces og enums er med i oversigten.

Alle stier nedenfor er relative til `src/main/java/com/gamehub/`.

```text
com/gamehub/
├── GameHubApplication.java
├── OpenApiConfig.java
├── controller/
│   ├── CitoAPIController.java
│   └── jpa/
│       ├── AuthController.java
│       ├── CoachController.java
│       ├── GameController.java
│       ├── ItemController.java
│       ├── MatchController.java
│       ├── PatchController.java
│       ├── PlayerController.java
│       ├── TeamController.java
│       ├── TeamStatisticsController.java    [foreslået flytning]
│       ├── TournamentController.java
│       └── VenueController.java
├── service/
│   ├── CitoAPIService.java
│   └── jpa/
│       ├── AppUserDetailsService.java
│       ├── CoachService.java
│       ├── GameService.java
│       ├── ItemService.java
│       ├── MatchService.java
│       ├── PatchService.java
│       ├── PlayerService.java
│       ├── RegistrationService.java
│       ├── TeamService.java
│       ├── TeamStatisticsService.java       [foreslået flytning]
│       ├── TournamentService.java
│       └── VenueService.java
├── repository/jpa/
│   ├── AppUserRepository.java
│   ├── ChampionRepository.java
│   ├── ChampionRoleRepository.java
│   ├── CoachRepository.java
│   ├── GameRepository.java
│   ├── ItemRepository.java
│   ├── MatchRepository.java
│   ├── MatchStatusHistoryRepository.java
│   ├── PatchRepository.java
│   ├── PlayerGameStatsRepository.java
│   ├── PlayerRepository.java
│   ├── PlayerStatisticsRepository.java
│   ├── TeamPlayerRepository.java
│   ├── TeamRepository.java
│   ├── TournamentRepository.java
│   ├── TournamentTeamRepository.java
│   └── VenueRepository.java
├── entity/jpa/
│   ├── AppUser.java
│   ├── Champion.java
│   ├── ChampionRole.java
│   ├── Coach.java
│   ├── Game.java
│   ├── Item.java
│   ├── Match.java
│   ├── MatchStatusHistory.java
│   ├── Patch.java
│   ├── Player.java
│   ├── PlayerGameItem.java
│   ├── PlayerGameItemId.java
│   ├── PlayerGameStats.java
│   ├── PlayerGameStatsId.java
│   ├── PlayerStatistics.java
│   ├── Team.java
│   ├── TeamCoach.java
│   ├── TeamCoachId.java
│   ├── TeamPlayer.java
│   ├── TeamPlayerId.java
│   ├── Tournament.java
│   ├── TournamentTeam.java
│   ├── TournamentTeamId.java
│   └── Venue.java
├── dto/
│   ├── AuthenticatedUserResponse.java
│   ├── CoachRequest.java
│   ├── CoachResponse.java
│   ├── GameResultRequest.java
│   ├── ItemRequest.java
│   ├── ItemResponse.java
│   ├── LoginRequest.java
│   ├── MatchDetailsResponse.java
│   ├── MatchRequest.java
│   ├── MatchResponse.java
│   ├── PatchRequest.java
│   ├── PatchResponse.java
│   ├── PlayerFilter.java
│   ├── PlayerGameItemResponse.java
│   ├── PlayerGameStatsResponse.java
│   ├── PlayerRequest.java
│   ├── PlayerResponse.java
│   ├── PlayerStatisticsResponse.java
│   ├── PlayerTeamHistory.java
│   ├── RegistrationRequest.java
│   ├── RegistrationResponse.java
│   ├── TeamDto.java
│   ├── TeamFilter.java
│   ├── TeamPlayerHistory.java
│   ├── TeamRequestDto.java
│   ├── TournamentFilter.java
│   ├── TournamentRequest.java
│   ├── TournamentResponse.java
│   ├── TournamentStandingResponse.java
│   ├── TournamentTeamResponse.java
│   ├── VenueRequest.java
│   └── VenueResponse.java
├── mapper/
│   ├── CoachMapper.java
│   ├── ItemMapper.java
│   ├── PatchMapper.java
│   ├── PlayerMapper.java
│   ├── TeamMapper.java
│   ├── TournamentMapper.java
│   └── VenueMapper.java
├── specification/
│   ├── PlayerSpecification.java
│   ├── TeamSpecification.java
│   └── TournamentSpecification.java
├── enums/
│   ├── MatchFormat.java
│   ├── MatchStatus.java
│   └── UserRole.java
├── exception/
│   ├── BusinessValidationException.java
│   ├── GlobalExceptionHandler.java
│   ├── ResourceConflictException.java
│   └── ResourceNotFoundException.java
└── security/
    └── SecurityConfig.java
```

Af de nuværende testfiler forventes `GameHubApplicationTests`, `AuthFlowIntegrationTests`, `AuthLoginTests`, `PlayerRepositoryIntegrationTests`, `RegistrationServiceTests`, `TournamentServiceIntegrationTests`, `MySqlTestConfiguration` og `TestEntities` som udgangspunkt bevaret og tilpasset efter behov. Nye målrettede tests kan være nødvendige for ændret adfærd. Testlisten er en forventning, ikke en bekræftelse af at testene passerer.

## Foreslået rækkefølge ved senere udførelse

1. Fastlæg en baseline for build og tests, og dokumentér eventuelle eksisterende fejl. Gruppen laver selv commits.
2. Fjern MongoDB, Neo4j og migreringskoden samt deres tests og konfiguration i ét sammenhængende trin, fordi migreringskoden afhænger af begge databaser. Afklar backupscriptets afhængighed og bevar Swagger til MySQL. Byg og kør relevante tests.
3. Fjern AI-coachen og bevar/flyt almindelig holdstatistik. Byg og kontrollér frontend og API.
4. Flyt funktionerne for medlemskab, spillerstatistik, win rate, kampresultater og turneringsstilling til Java i mindre, testede deltrin. Bevar transaktioner og låsning; tilpas SQL-tests og fjern hver procedure/funktion først, når den er erstattet. Flyt statushistorik fra triggeren til Java. Byg og test efter hvert deltrin.
5. Fjern statistik-eventen, bevar tabellen og tilføj verificerede standarddata i korrekt init-rækkefølge. Test frisk MySQL-initialisering og frontendens statistikopslag.
6. Opdatér dokumentation og kontrollér samlet opstart, Swagger for MySQL, auth og de bevarede API'er. Kør relevante tests igen.
7. Tag separat stilling til Cito kontra valuta-API og de nye billet-, merchandise- eller andre domæneidéer. De implementeres ikke automatisk som del af oprydningen.

Hvert større trin skal holdes i en tilstand, hvor projektet kan bygge. For hvert trin foreslås en commit-besked, men kun gruppen udfører commits.

## Kontrol før og efter oprydning

- Byg og kør relevante tests efter hvert godkendt større trin; integrationstestene kan kræve Docker og MySQL-Testcontainers.
- Kontrollér registrering, login, logout, CSRF og adgang for både `USER` og `ADMIN`.
- Kontrollér spilleropslag og korrekte standardstatistikker på en ny installation uden statistik-eventen.
- Kontrollér, at Swagger stadig viser MySQL-endpoints, og at MongoDB-/Neo4j-endpoints ikke længere vises efter oprydningen.
- Unit-test de flyttede beregninger og valideringer, herunder grænsetilfælde. Integrationstest kampresultater, turneringsstilling, rollback, låsning og statushistorik før de gamle SQL-objekter fjernes.
- Test den bevarede eller senere valgte eksterne API-integration med simulerede svar; verificér live-adgang særskilt, når API-valget er truffet.
- Opdatér vejledninger, så opstart og test kan gentages af gruppen og i CI.

Build, tests, frontend og eksternt API er ikke kørt eller verificeret under denne skrivebordsanalyse. Ændringer i dette dokument kræver stadig en aftalt plan, før de udføres. Gruppens medlemmer laver selv alle commits og pushes.
