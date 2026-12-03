package com.gamehub.controller.document;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.service.document.MongoPlayerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/mongodb/players")
@RequiredArgsConstructor
@Tag(
        name = "MongoDB",
        description = "GameHub resources stored in the MongoDB database"
)
public class MongoPlayerController {

    private final MongoPlayerService playerService;

    @Operation(summary = "Create a player in MongoDB")
    @PostMapping
    public ResponseEntity<PlayerResponse> create(
            @Valid @RequestBody PlayerRequest request) {

        PlayerResponse player = playerService.create(request);

        return ResponseEntity.created(
                URI.create("/api/mongodb/players/" + player.id())
        ).body(player);
    }

    @Operation(summary = "Get a MongoDB player by ID")
    @GetMapping("/{id}")
    public ResponseEntity<PlayerResponse> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(playerService.getById(id));
    }

    @Operation(summary = "Find a MongoDB player by nickname")
    @GetMapping("/lookup")
    public ResponseEntity<PlayerResponse> getByNickname(
            @RequestParam String nickname) {

        return ResponseEntity.ok(playerService.getByNickname(nickname));
    }

    @Operation(summary = "List MongoDB players")
    @GetMapping
    public ResponseEntity<Page<PlayerResponse>> getAll(
            @ParameterObject @ModelAttribute PlayerFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                playerService.getAll(filter, pageable)
        );
    }

    @Operation(summary = "Get a MongoDB player's team history")
    @GetMapping("/{id}/teams")
    public ResponseEntity<PlayerTeamHistory> getTeamHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(playerService.getTeamHistory(id));
    }

    @Operation(summary = "Update a MongoDB player")
    @PutMapping("/{id}")
    public ResponseEntity<PlayerResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PlayerRequest request) {

        return ResponseEntity.ok(
                playerService.update(id, request)
        );
    }

    @Operation(summary = "Delete a MongoDB player")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @PathVariable Long id) {

        playerService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}