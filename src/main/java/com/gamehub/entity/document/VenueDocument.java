package com.gamehub.entity.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "venues")
public class VenueDocument {

    @Id
    private Long id;

    private String name;
    private String city;
    private String country;
    private Integer capacity;

    public VenueDocument() {
    }

    public VenueDocument(
            Long id,
            String name,
            String city,
            String country,
            Integer capacity
    ) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.country = country;
        this.capacity = capacity;
    }

    

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }


    
}