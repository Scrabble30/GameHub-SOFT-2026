package com.gamehub.service;

import com.gamehub.entity.Coach;
import com.gamehub.entity.Player;
import com.gamehub.entity.Team;
import com.gamehub.entity.TeamCoach;
import com.gamehub.entity.TeamPlayer;
import com.gamehub.entity.TeamPlayerId;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.TeamCoachRepository;
import com.gamehub.repository.TeamPlayerRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class MembershipService {
    private final EntityManager entities;
    private final TeamPlayerRepository players;
    private final TeamCoachRepository coaches;

    public TeamPlayer joinPlayer(Long teamId, Long playerId) {
        Player player = lockMember(Player.class, playerId);
        if (players.existsByTeam_IdAndPlayer_IdAndLeftAtIsNull(teamId, playerId)) {
            throw new ResourceConflictException("Player is already an active member of this team.");
        }
        LocalDateTime start = LocalDateTime.now().withNano(0);
        while (players.existsById(new TeamPlayerId(teamId, playerId, start))) {
            start = start.plusSeconds(1);
        }
        return savePlayerPeriod(teamId, player, start, null);
    }

    public TeamPlayer savePlayer(Long teamId, Long playerId, LocalDateTime start, LocalDateTime end) {
        validateDates(start, end);
        return savePlayerPeriod(teamId, lockMember(Player.class, playerId), start, end);
    }

    /** Delete one explicitly identified membership period. */
    public void deletePlayerPeriod(Long teamId, Long playerId, LocalDateTime joinedAt) {
        TeamPlayerId id = new TeamPlayerId(teamId, playerId, joinedAt);
        TeamPlayer period = players.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player membership not found."));
        players.delete(period);
        players.flush();
    }

    private TeamPlayer savePlayerPeriod(Long teamId, Player player, LocalDateTime start, LocalDateTime end) {
        Team team = findTeam(teamId);
        for (var period : players.findByTeam_IdAndPlayer_Id(teamId, player.getId())) {
            checkOverlap(start, end, period.getId().getJoinedAt(), period.getLeftAt());
        }
        return players.save(new TeamPlayer(team, player, start, end));
    }

    public void saveCoach(Long teamId, Long coachId, LocalDateTime joinedAt, LocalDateTime leftAt) {
        validateDates(joinedAt, leftAt);
        Coach coach = lockMember(Coach.class, coachId);
        Team team = findTeam(teamId);
        for (TeamCoach period : coaches.findByTeam_IdAndCoach_Id(teamId, coachId)) {
            checkOverlap(joinedAt, leftAt, period.getId().getJoinedAt(), period.getLeftAt());
        }
        entities.merge(new TeamCoach(team, coach, joinedAt, leftAt));
    }

    private Team findTeam(Long id) {
        Team team = entities.find(Team.class, id);
        if (team == null) throw new ResourceNotFoundException("Team not found.");
        return team;
    }

    private <T> T lockMember(Class<T> type, Long id) {
        T member = entities.find(type, id, LockModeType.PESSIMISTIC_WRITE);
        if (member == null) throw new ResourceNotFoundException(type.getSimpleName() + " not found.");
        return member;
    }

    static void validateDates(LocalDateTime joinedAt, LocalDateTime leftAt) {
        if ((joinedAt != null && joinedAt.getNano() != 0) || (leftAt != null && leftAt.getNano() != 0)) {
            throw new BusinessValidationException("Membership times use whole seconds.");
        }
        if (joinedAt == null || (leftAt != null && !leftAt.isAfter(joinedAt))) {
            throw new BusinessValidationException("A membership needs a start and an optional later end.");
        }
    }

    static void checkOverlap(LocalDateTime joinedAt, LocalDateTime leftAt,
                             LocalDateTime otherJoinedAt, LocalDateTime otherLeftAt) {
        if (joinedAt.equals(otherJoinedAt)) return; // Updating this period's end.
        boolean startsBeforeOtherEnds = otherLeftAt == null || joinedAt.isBefore(otherLeftAt);
        boolean endsAfterOtherStarts = leftAt == null || leftAt.isAfter(otherJoinedAt);
        if (startsBeforeOtherEnds && endsAfterOtherStarts) {
            throw new BusinessValidationException("Membership periods overlap.");
        }
    }
}
