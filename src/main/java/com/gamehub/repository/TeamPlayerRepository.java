package com.gamehub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.TeamPlayer;
import com.gamehub.entity.TeamPlayerId;

public interface TeamPlayerRepository
        extends JpaRepository<TeamPlayer, TeamPlayerId> {

    List<TeamPlayer> findByTeam_IdAndPlayer_Id(Long teamId, Long playerId);

    List<TeamPlayer> findByPlayer_Id(Long playerId);

    List<TeamPlayer> findByPlayer_IdOrderById_JoinedAtAsc(Long playerId);

    List<TeamPlayer> findByTeam_Id(Long teamId);

    List<TeamPlayer> findByTeam_IdOrderById_JoinedAtAsc(Long teamId);

    boolean existsByTeam_IdAndPlayer_IdAndLeftAtIsNull(Long teamId, Long playerId);
}
