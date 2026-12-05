package com.gamehub.service.jpa;

import com.gamehub.entity.jpa.Coach;
import com.gamehub.entity.jpa.Player;
import com.gamehub.entity.jpa.Team;
import com.gamehub.entity.jpa.TeamCoach;
import com.gamehub.entity.jpa.TeamPlayer;
import com.gamehub.entity.jpa.TeamPlayerId;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.TeamPlayerRepository;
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

    private TeamPlayer savePlayerPeriod(Long teamId, Player player, LocalDateTime start, LocalDateTime end) {
        Team team = findTeam(teamId);
        for (var period : players.findByTeam_IdAndPlayer_Id(teamId, player.getId())) {
            checkOverlap(start, end, period.getId().getJoinedAt(), period.getLeftAt());
        }
        return players.save(new TeamPlayer(team, player, start, end));
    }

    public void saveCoach(Long teamId, Long coachId, LocalDateTime start, LocalDateTime end) {
        validateDates(start, end);
        Coach coach = lockMember(Coach.class, coachId);
        Team team = findTeam(teamId);
        var periods = entities.createQuery("""
                select c from TeamCoach c where c.team.id = :team and c.coach.id = :coach
                """, TeamCoach.class).setParameter("team", teamId).setParameter("coach", coachId).getResultList();
        for (var period : periods) {
            checkOverlap(start, end, period.getId().getJoinedAt(), period.getLeftAt());
        }
        entities.merge(new TeamCoach(team, coach, start, end));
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

    static void validateDates(LocalDateTime start, LocalDateTime end) {
        if ((start != null && start.getNano() != 0) || (end != null && end.getNano() != 0)) {
            throw new BusinessValidationException("Membership times use whole seconds.");
        }
        if (start == null || (end != null && !end.isAfter(start))) {
            throw new BusinessValidationException("A membership needs a start and an optional later end.");
        }
    }

    static void checkOverlap(LocalDateTime start, LocalDateTime end, LocalDateTime otherStart, LocalDateTime otherEnd) {
        if (start.equals(otherStart)) return; // Updating this period's end.
        boolean startsBeforeOtherEnds = otherEnd == null || start.isBefore(otherEnd);
        boolean endsAfterOtherStarts = end == null || end.isAfter(otherStart);
        if (startsBeforeOtherEnds && endsAfterOtherStarts) {
            throw new BusinessValidationException("Membership periods overlap.");
        }
    }
}
