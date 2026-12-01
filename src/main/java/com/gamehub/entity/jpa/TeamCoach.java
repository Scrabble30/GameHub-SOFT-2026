package com.gamehub.entity.jpa;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "team_coaches")
public class TeamCoach {

    @EmbeddedId
    private TeamCoachId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("teamId")
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("coachId")
    @JoinColumn(name = "coach_id", nullable = false)
    private Coach coach;

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    public TeamCoach(
            Team team,
            Coach coach,
            LocalDateTime joinedAt,
            LocalDateTime leftAt
    ) {
        this.team = team;
        this.coach = coach;
        this.id = new TeamCoachId(
                team.getId(),
                coach.getId(),
                joinedAt
        );
        this.leftAt = leftAt;
    }
}