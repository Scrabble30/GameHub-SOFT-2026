package com.gamehub.repository.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.TeamCoach;
import com.gamehub.entity.jpa.TeamCoachId;

public interface TeamCoachRepository extends JpaRepository<TeamCoach, TeamCoachId> {

    List<TeamCoach> findByTeam_IdAndCoach_Id(Long teamId, Long coachId);
}
