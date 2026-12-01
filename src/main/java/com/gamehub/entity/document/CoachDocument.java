package com.gamehub.entity.document;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaches")
public class CoachDocument {

    @Id
    private Long id;

    private String name;
    private String nickname;
    private String nationality;

    private List<TeamMembership> teamHistory;

    public CoachDocument() {
    }

    public static class TeamMembership {

        private Long teamId;
        private LocalDateTime joinedAt;
        private LocalDateTime leftAt;

        public TeamMembership() {
        }

        public TeamMembership(
                Long teamId,
                LocalDateTime joinedAt,
                LocalDateTime leftAt
        ) {
            this.teamId = teamId;
            this.joinedAt = joinedAt;
            this.leftAt = leftAt;
        }

        public Long getTeamId() {
            return teamId;
        }

        public void setTeamId(Long teamId) {
            this.teamId = teamId;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }

        public void setJoinedAt(LocalDateTime joinedAt) {
            this.joinedAt = joinedAt;
        }

        public LocalDateTime getLeftAt() {
            return leftAt;
        }

        public void setLeftAt(LocalDateTime leftAt) {
            this.leftAt = leftAt;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public List<TeamMembership> getTeamHistory() { return teamHistory; }
    public void setTeamHistory(List<TeamMembership> teamHistory) {
        this.teamHistory = teamHistory;
    }
}