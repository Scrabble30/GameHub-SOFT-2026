package com.gamehub.entity.document;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "player_ai_analysis")
public class PlayerAiAnalysisDocument {

    @Id
    private String id;

    private Long playerId;
    private Long teamId;
    private String question;
    private String analysis;
    private LocalDateTime generatedAt;

    public PlayerAiAnalysisDocument() {
    }

    public PlayerAiAnalysisDocument(
            Long playerId,
            Long teamId,
            String question,
            String analysis,
            LocalDateTime generatedAt
    ) {
        this.id = playerId + ":" + teamId;
        this.playerId = playerId;
        this.teamId = teamId;
        this.question = question;
        this.analysis = analysis;
        this.generatedAt = generatedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}