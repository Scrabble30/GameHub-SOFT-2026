package com.gamehub.controller.jpa;

import com.gamehub.service.jpa.TeamStatisticsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mysql/players/{playerId}/teams/{teamId}")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class TeamStatisticsController {

    private final TeamStatisticsService statisticsService;

    public TeamStatisticsController(TeamStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @Operation(summary = "Get statistics for a player's team")
    @GetMapping("/statistics")
    public List<TeamStatisticsService.PlayerStatistics> getStatistics(
            @PathVariable Long playerId, @PathVariable Long teamId) {
        return statisticsService.getStatistics(playerId, teamId);
    }
}
