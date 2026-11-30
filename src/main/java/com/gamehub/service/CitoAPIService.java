package com.gamehub.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class CitoAPIService {

    @Value("${cito.api-key}")
    private String apiKey;

    private final RestClient restClient;

    public CitoAPIService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.citoapi.com")
                .build();
    }

    public String getPlayerStats(String playerIdOrSlug) {
        return restClient.get()
                .uri("/api/v1/lol/players/{playerId}/stats", playerIdOrSlug)
                .header("x-api-key", apiKey)
                .retrieve()
                .body(String.class);
    }

    public String getPlayers(int limit, int offset) {
        return getPage("/api/v1/lol/players", limit, offset, false);
    }

    public String getTeams(int limit, int offset) {
        return getPage("/api/v1/lol/teams", limit, offset, false);
    }

    public String getCompletedMatches(int limit, int offset) {
        return getPage("/api/v1/lol/matches", limit, offset, true);
    }

    public String getMatchGames(String matchId) {
        return getMatchDetail("/api/v1/lol/matches/{matchId}/games", matchId);
    }

    public String getMatchPlayerStats(String matchId) {
        return getMatchDetail("/api/v1/lol/matches/{matchId}/player-stats", matchId);
    }

    private String getPage(String path, int limit, int offset, boolean completedOnly) {
        if (limit < 1 || limit > 100 || offset < 0) {
            throw new IllegalArgumentException("limit must be between 1 and 100 and offset must be non-negative");
        }
        return restClient.get()
                .uri(builder -> {
                    var uri = builder.path(path).queryParam("limit", limit).queryParam("offset", offset);
                    if (completedOnly) {
                        uri.queryParam("state", "completed");
                    }
                    return uri.build();
                })
                .header("x-api-key", apiKey)
                .retrieve()
                .body(String.class);
    }

    private String getMatchDetail(String path, String matchId) {
        return restClient.get()
                .uri(path, matchId)
                .header("x-api-key", apiKey)
                .retrieve()
                .body(String.class);
    }
}
