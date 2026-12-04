package com.gamehub.service.document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.gamehub.dto.PlayerFilter;
import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.dto.PlayerTeamHistory;
import com.gamehub.entity.document.MatchDocument;
import com.gamehub.entity.document.PlayerDocument;
import com.gamehub.entity.document.TeamDocument;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.migrationlogic.documentdb.documentmappers.MongoPlayerMapper;
import com.gamehub.repository.document.PlayerAiAnalysisDocumentRepository;
import com.gamehub.repository.document.PlayerDocumentRepository;
import com.gamehub.repository.document.TeamDocumentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MongoPlayerService {

    private final PlayerDocumentRepository playerRepository;
    private final TeamDocumentRepository teamRepository;
    private final PlayerAiAnalysisDocumentRepository aiAnalysisRepository;

    private final MongoPlayerMapper playerMapper;
    private final MongoIdSequenceService sequenceService;
    private final MongoTemplate mongoTemplate;

    // CREATE
    public PlayerResponse create(PlayerRequest request) {

        String nickname = normalizeNickname(request.nickname());

        if (playerRepository.existsByNicknameIgnoreCase(nickname)) {
            throw new ResourceConflictException(
                    "Player with nickname '" + nickname + "' already exists."
            );
        }

        // Find the highest existing ID, including migrated documents.
        long currentMaximumId = playerRepository.findFirstByOrderByIdDesc()
                .map(PlayerDocument::getId)
                .orElse(0L);

        PlayerDocument player = playerMapper.toNewDocument(request);

        player.setId(sequenceService.nextId("players", currentMaximumId));
        player.setNickname(nickname);
        player.setCreatedAt(LocalDateTime.now().withNano(0));

        try {
            return playerMapper.toResponse(
                    playerRepository.save(player)
            );
        } catch (DuplicateKeyException ex) {
            throw new ResourceConflictException(
                    "Player with nickname '" + nickname + "' already exists."
            );
        }
    }

    // READ ONE
    public PlayerResponse getById(Long id) {
        return playerMapper.toResponse(findById(id));
    }

    // READ BY NICKNAME
    public PlayerResponse getByNickname(String nickname) {

        String value = nickname == null ? "" : nickname.trim();

        PlayerDocument player = playerRepository
                .findByNicknameIgnoreCase(value)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Player not found: " + value
                ));

        return playerMapper.toResponse(player);
    }

    // READ ALL WITH FILTERING AND PAGINATION
    public Page<PlayerResponse> getAll(
            PlayerFilter filter,
            Pageable pageable
    ) {

        String nickname = filter.nickname();

        Page<PlayerDocument> players;

        if (nickname != null && !nickname.isBlank()) {
            players = playerRepository.findByNicknameContainingIgnoreCase(
                    nickname.trim(),
                    pageable
            );
        } else {
            players = playerRepository.findAll(pageable);
        }

        return players.map(playerMapper::toResponse);
    }

    // READ EMBEDDED TEAM HISTORY
    public PlayerTeamHistory getTeamHistory(Long playerId) {

        PlayerDocument player = findById(playerId);

        List<PlayerDocument.TeamMembership> history =
                player.getTeamHistory() == null
                        ? List.of()
                        : player.getTeamHistory();

        List<Long> teamIds = history.stream()
                .map(PlayerDocument.TeamMembership::getTeamId)
                .distinct()
                .toList();

        // Team names are kept in the separate teams collection.
        Map<Long, String> teamNames = teamRepository.findAllById(teamIds)
                .stream()
                .collect(Collectors.toMap(
                        TeamDocument::getId,
                        TeamDocument::getName
                ));

        var memberships = history.stream()
                .map(membership -> new PlayerTeamHistory.Membership(
                        membership.getTeamId(),
                        teamNames.getOrDefault(
                                membership.getTeamId(),
                                "Unknown team"
                        ),
                        membership.getJoinedAt(),
                        membership.getLeftAt()
                ))
                .toList();

        return new PlayerTeamHistory(
                player.getId(),
                player.getNickname(),
                memberships
        );
    }

    // UPDATE
    public PlayerResponse update(Long id, PlayerRequest request) {

        PlayerDocument player = findById(id);
        String nickname = normalizeNickname(request.nickname());

        if (!player.getNickname().equalsIgnoreCase(nickname)
                && playerRepository.existsByNicknameIgnoreCaseAndIdNot(
                        nickname, id)) {
            throw new ResourceConflictException(
                    "Player with nickname '" + nickname + "' already exists."
            );
        }

        // Only update the nickname.
        // Preserve createdAt, teamHistory and statistics.
        player.setNickname(nickname);

        try {
            return playerMapper.toResponse(
                    playerRepository.save(player)
            );
        } catch (DuplicateKeyException ex) {
            throw new ResourceConflictException(
                    "Player with nickname '" + nickname + "' already exists."
            );
        }
    }

    // DELETE
    public void deleteById(Long id) {

        PlayerDocument player = findById(id);

        boolean hasTeamHistory =
                player.getTeamHistory() != null
                        && !player.getTeamHistory().isEmpty();

        // Check whether a match contains statistics for this player.
        boolean hasMatchStatistics = mongoTemplate.exists(
                Query.query(
                        Criteria.where("games.playerStats.playerId").is(id)
                ),
                MatchDocument.class
        );

        boolean hasAiAnalysis = aiAnalysisRepository.existsByPlayerId(id);

        boolean hasCareerStatistics = player.getStatistics() != null;

       
                 if (hasTeamHistory || hasCareerStatistics || hasMatchStatistics || hasAiAnalysis) {throw new ResourceConflictException(
            "The player cannot be deleted because related GameHub data references the player."
        );
    }
        playerRepository.delete(player);
    }

    private PlayerDocument findById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Player with id " + id + " not found."
                ));
    }

    private String normalizeNickname(String nickname) {

        String value = nickname == null ? "" : nickname.trim();

        if (value.length() < 2 || value.length() > 100) {
            throw new BusinessValidationException(
                    "Nickname must be between 2 and 100 characters after trimming."
            );
        }

        return value;
    }
}