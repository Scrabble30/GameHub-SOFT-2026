package com.gamehub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.TeamCoach;
import com.gamehub.entity.TeamCoachId;

public interface TeamCoachRepository extends JpaRepository<TeamCoach, TeamCoachId> {

    List<TeamCoach> findByTeam_IdAndCoach_Id(Long teamId, Long coachId);
}
