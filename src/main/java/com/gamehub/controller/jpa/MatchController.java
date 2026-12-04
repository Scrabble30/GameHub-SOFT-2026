package com.gamehub.controller.jpa;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.GameResultRequest;
import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.service.jpa.MatchService;

@RestController
@RequestMapping("/api/mysql/matches")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @Operation(summary = "List matches")
    @GetMapping
    public Page<MatchDetailsResponse> getMatches(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return matchService.getMatches(pageable);
    }

    @Operation(summary = "Get a match by ID")
    @GetMapping("/{id}")
    public MatchDetailsResponse getMatch(@PathVariable Long id) {
        return matchService.getMatch(id);
    }

    @Operation(summary = "Record a game result")
    @PostMapping("/{id}/games/results")
    public ResponseEntity<Void> recordGameResult(
            @PathVariable Long id,
            @RequestBody GameResultRequest request) {

        matchService.recordGameResult(id, request);

        return ResponseEntity.noContent().build();
    }
}
