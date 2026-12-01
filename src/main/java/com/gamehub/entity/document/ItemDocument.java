package com.gamehub.entity.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "items")
public class ItemDocument {

    @Id
    private Long id;

    private Integer externalItemId;
    private String name;
    private String description;
    private Integer goldCost;

    public ItemDocument() {
    }

    public ItemDocument(
            Long id,
            Integer externalItemId,
            String name,
            String description,
            Integer goldCost
    ) {
        this.id = id;
        this.externalItemId = externalItemId;
        this.name = name;
        this.description = description;
        this.goldCost = goldCost;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getExternalItemId() { return externalItemId; }
    public void setExternalItemId(Integer externalItemId) {
        this.externalItemId = externalItemId;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getGoldCost() { return goldCost; }
    public void setGoldCost(Integer goldCost) { this.goldCost = goldCost; }
}