package com.gamehub.mapper;

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.entity.jpa.Venue;

import org.springframework.stereotype.Component;

@Component
public class VenueMapper {

    // Turn the incoming data into a new entity.
    public Venue toEntity(VenueRequest request) {
        return new Venue(
                request.name().trim(),
                request.city().trim(),
                request.country().trim(),
                request.capacity());
    }

    // Return only the fields included in the API response.
    public VenueResponse toResponse(Venue venue) {
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getCity(),
                venue.getCountry(),
                venue.getCapacity());
    }
}
