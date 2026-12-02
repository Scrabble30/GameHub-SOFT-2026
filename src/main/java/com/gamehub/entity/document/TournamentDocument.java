
package com.gamehub.entity.document;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tournaments")
public class TournamentDocument {

    @Id
    private Long id;

    private String name;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;
    private Long venueId;
    private VenueSummary venue;

    private List<RegisteredTeam> registeredTeams;

    public TournamentDocument() {
    }

    public TournamentDocument(
            Long id,
            String name,
            LocalDateTime startDate,
            LocalDateTime endDate,
            LocalDateTime createdAt,
            List<RegisteredTeam> registeredTeams
    ) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = createdAt;
        this.registeredTeams = registeredTeams;
    }

    public static class VenueSummary {

        private Long venueId;
        private String name;
        private String city;
        private String country;
        private Integer capacity;

        public VenueSummary() {
        }

        public VenueSummary(
                Long venueId,
                String name,
                String city,
                String country,
                Integer capacity
        ) {
            this.venueId = venueId;
            this.name = name;
            this.city = city;
            this.country = country;
            this.capacity = capacity;
        }

        public Long getVenueId() { return venueId; }
        public void setVenueId(Long venueId) { this.venueId = venueId; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }

        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }
    }

    public static class RegisteredTeam {

        private Long teamId;
        private LocalDateTime registeredAt;

        public RegisteredTeam() {
        }

        public RegisteredTeam(Long teamId, LocalDateTime registeredAt) {
            this.teamId = teamId;
            this.registeredAt = registeredAt;
        }

        public Long getTeamId() { return teamId; }
        public void setTeamId(Long teamId) { this.teamId = teamId; }

        public LocalDateTime getRegisteredAt() { return registeredAt; }
        public void setRegisteredAt(LocalDateTime registeredAt) {
            this.registeredAt = registeredAt;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<RegisteredTeam> getRegisteredTeams() {
        return registeredTeams;
    }

    public void setRegisteredTeams(List<RegisteredTeam> registeredTeams) {
        this.registeredTeams = registeredTeams;
    }

    public Long getVenueId() { return venueId; }
    public void setVenueId(Long venueId) { this.venueId = venueId; }

    public VenueSummary getVenue() { return venue; }
    public void setVenue(VenueSummary venue) { this.venue = venue; }
}
