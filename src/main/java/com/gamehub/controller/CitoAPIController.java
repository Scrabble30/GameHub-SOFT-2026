package com.gamehub.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.service.CitoAPIService;

@RestController
public class CitoAPIController {

    private final CitoAPIService citoAPIClient;

    public CitoAPIController(CitoAPIService citoAPIClient) {
        this.citoAPIClient = citoAPIClient;
    }

    @GetMapping("/api/cito/lol/players/{playerIdOrSlug}/stats")
    public String getPlayerStats(@PathVariable String playerIdOrSlug) {
        return citoAPIClient.getPlayerStats(playerIdOrSlug);
    }

    @GetMapping("/api/cito/lol/players")
    public String getPlayers(@RequestParam(defaultValue = "10") int limit,
                             @RequestParam(defaultValue = "0") int offset) {
        return citoAPIClient.getPlayers(limit, offset);
    }

    @GetMapping("/api/cito/lol/teams")
    public String getTeams(@RequestParam(defaultValue = "10") int limit,
                           @RequestParam(defaultValue = "0") int offset) {
        return citoAPIClient.getTeams(limit, offset);
    }

    @GetMapping("/api/cito/lol/matches")
    public String getCompletedMatches(@RequestParam(defaultValue = "10") int limit,
                                      @RequestParam(defaultValue = "0") int offset) {
        return citoAPIClient.getCompletedMatches(limit, offset);
    }

    @GetMapping("/api/cito/lol/matches/{matchId}/games")
    public String getMatchGames(@PathVariable String matchId) {
        return citoAPIClient.getMatchGames(matchId);
    }

    @GetMapping("/api/cito/lol/matches/{matchId}/player-stats")
    public String getMatchPlayerStats(@PathVariable String matchId) {
        return citoAPIClient.getMatchPlayerStats(matchId);
    }
}
