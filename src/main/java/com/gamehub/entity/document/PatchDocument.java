package com.gamehub.entity.document;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "patches")
public class PatchDocument {

    @Id
    private Long id;

    private String version;
    private LocalDate releaseDate;

    public PatchDocument() {
    }

    public PatchDocument(
            Long id,
            String version,
            LocalDate releaseDate
    ) {
        this.id = id;
        this.version = version;
        this.releaseDate = releaseDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
}