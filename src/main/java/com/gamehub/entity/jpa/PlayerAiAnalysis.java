package com.gamehub.entity.jpa;

import java.time.LocalDateTime;

import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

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
@Table(name = "player_ai_analysis")
public class PlayerAiAnalysis {

    @EmbeddedId
    private PlayerAiAnalysisId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("playerId")
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("teamId")
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(nullable = false, length = 1000)
    private String question;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String analysis;

    @Generated(event = EventType.INSERT)
    @Column(
        name = "generated_at",
        insertable = false,
        updatable = false
    )
    private LocalDateTime generatedAt;

    public PlayerAiAnalysis(
            Player player,
            Team team,
            String question,
            String analysis
    ) {
        this.player = player;
        this.team = team;
        this.id = new PlayerAiAnalysisId(
                player.getId(),
                team.getId()
        );
        this.question = question;
        this.analysis = analysis;
    }
}