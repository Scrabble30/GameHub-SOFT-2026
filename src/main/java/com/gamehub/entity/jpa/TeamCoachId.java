package com.gamehub.entity.jpa;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class TeamCoachId implements Serializable {

    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "coach_id")
    private Long coachId;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;
}