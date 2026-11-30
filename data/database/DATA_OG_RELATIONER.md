# Data og relationer

## Hvor kommer data fra?

Oversigten gælder for det fælles datasæt i populatorfilerne. Lokale id'er er database-id'er, ikke Citos id'er. Der er huller i id-rækken, så et interval indeholder ikke nødvendigvis alle tal.

| Data | Ægte kilde eller testdata? |
| --- | --- |
| Spillere, id 1–10 | Oprindelige testspillere, fx Frost og Shadow. |
| Spillere, id 11–159 | 149 nicknames importeret fra Cito. Spillernes holdtilknytninger er ikke nødvendigvis fra Cito. |
| Spillere, id 170–179 og 200–219 | 30 spillernavne fra Cito-prøveimporterne med statistik for tre matches. |
| Spillere, id 474–986 | 471 opdigtede spillere med `TEST roster` eller `TEST fill` i navnet. |
| Hold og turneringer | Oprindelige eksempeldata er blandet med hold og turneringer fra Cito. |
| Matches, id 1–6 | Oprindelige testmatches med tilhørende teststatistik. |
| Matches, id 7–161 | Matchoplysninger fra Cito, fx deltagende hold, format og vinder. Nogle har senere fået opdigtede games. |
| Games i match 7–9 | Syv games og deres spillerstatistik fra Cito-prøveimporterne. Start- og sluttider er anslåede. |
| Games i match 10–19 | 23 opdigtede games med opdigtede spillerstatistikker. De er tilføjet til Cito-matches. |
| Coaches | Alle 100 coaches og deres holdtilknytninger er opdigtede. Personnavnene er opfundet; nicknames kan stadig starte med `TEST-C`. |
| Items | Alle 100 itemnavne, Riot-id'er og priser er fra Riot Data Dragon 16.23.1. Tilknytninger til spillere og games er opdigtede. |
| Patches og venues | Alle 10 patches og 14 venues er testdata. Patchen på et game er ikke verificeret som den rigtige. |
| Champions | Championnavnene er League-navne. Nogle udgivelsesdatoer er standarddatoer og derfor ikke pålidelige. |

De fleste holdtilknytninger er lavet som testdata, også når selve spilleren er importeret fra Cito. Tilmeldingsdatoer kan være opdigtede eller anslåede. Cito-spillere og statistikker er matchet via nickname, så identiteten er ikke verificeret via et gemt Cito-id. Data fra forskellige kilder er blandet, og databasen har ikke et kildefelt på hver række.

## Se coach → hold

Kopiér kun SQL-teksten mellem de tre backticks ind i MySQL — ikke selve backticks eller `sql`. `NULL` i `left_at` betyder, at der ikke er registreret en slutdato.

```sql
SELECT c.id AS coach_id, c.name AS coach, t.name AS hold,
       tc.joined_at, tc.left_at
FROM team_coaches tc
JOIN coaches c ON c.id = tc.coach_id
JOIN teams t ON t.id = tc.team_id
ORDER BY c.id
LIMIT 20;
```

## Se item → spiller → game → match

Et item er knyttet til et game gennem en bestemt spillers statistik. `item_slot` viser pladsen i spillerens build.

```sql
SELECT g.match_id, g.id AS game_id, p.nickname,
       i.name AS item, i.external_item_id AS riot_item_id, pgi.item_slot
FROM player_game_items pgi
JOIN games g ON g.id = pgi.game_id
JOIN players p ON p.id = pgi.player_id
JOIN items i ON i.id = pgi.item_id
ORDER BY g.id, p.nickname, pgi.item_slot
LIMIT 20;
```
