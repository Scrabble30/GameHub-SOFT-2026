package com.gamehub.controller.jpa;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamehub.dto.MatchDetailsResponse;
import com.gamehub.service.jpa.MatchService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/matches")
@Tag(name = "MySQL", description = "GameHub resources stored in the MySQL database")
public class MatchController {

    private final MatchService matchService;

    @Operation(summary = "List matches")
    @GetMapping
    public Page<MatchDetailsResponse> getAllMatches(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return matchService.getAllMatches(pageable);
    }

    @Operation(summary = "Get a match by ID")
    @GetMapping("/{id}")
    public MatchDetailsResponse getMatchById(@PathVariable Long id) {
        return matchService.getMatchById(id);
    }
}
