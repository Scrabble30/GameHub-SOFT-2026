package com.gamehub.controller.jpa;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerStatisticsResponse;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.service.jpa.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mysql/players")
@RequiredArgsConstructor
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class PlayerController {

    private final PlayerService playerService;

    @Operation(summary = "Create a player")
    @PostMapping
    public ResponseEntity<PlayerResponse> create(@Valid @RequestBody PlayerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(playerService.create(request));
    }

    @Operation(summary = "Get a player by ID")
    @GetMapping("/{id}")
    public ResponseEntity<PlayerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(playerService.getById(id));
    }

    @Operation(summary = "Find a player by nickname")
    @GetMapping("/lookup")
    public ResponseEntity<PlayerResponse> getByNickname(@RequestParam String nickname) {
        return ResponseEntity.ok(playerService.getByNickname(nickname.trim()));
    }

    @Operation(summary = "Get a player's team history")
    @GetMapping("/{id}/teams")
    public ResponseEntity<PlayerTeamHistory> getTeamHistory(@PathVariable Long id) {
        return ResponseEntity.ok(playerService.getTeamHistory(id));
    }

    @Operation(summary = "List players")
    @GetMapping
    public ResponseEntity<Page<PlayerResponse>> getAll(
            @ParameterObject @ModelAttribute PlayerFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(playerService.getAll(filter, pageable));
    }

    @Operation(summary = "Update a player")
    @PutMapping("/{id}")
    public ResponseEntity<PlayerResponse> update(@PathVariable Long id, @Valid @RequestBody PlayerRequest request) {
        return ResponseEntity.ok(playerService.update(id, request));
    }

    @Operation(summary = "Delete a player")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        playerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Return aggregated career statistics for a player.
    @Operation(summary = "Get a player's career statistics")
    @GetMapping("/{id}/statistics")
    public ResponseEntity<PlayerStatisticsResponse> getStatistics(@PathVariable Long id) {
        return ResponseEntity.ok(playerService.getStatistics(id));
    }
}
