package com.gamehub.service.jpa;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamehub.dto.VenueRequest;
import com.gamehub.dto.VenueResponse;
import com.gamehub.entity.jpa.Venue;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.VenueMapper;
import com.gamehub.repository.jpa.VenueRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VenueService {

    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;

    @Transactional
    public VenueResponse createVenue(VenueRequest request) {
        Venue venue = venueMapper.toEntity(request);

        return venueMapper.toResponse(venueRepository.save(venue));
    }

    public VenueResponse getVenueById(Long id) {
        return venueMapper.toResponse(getVenueOrThrow(id));
    }

    public Page<VenueResponse> getAllVenues(Pageable pageable) {
        return venueRepository.findAll(pageable)
                .map(venueMapper::toResponse);
    }

    @Transactional
    public VenueResponse updateVenue(Long id, VenueRequest request) {
        Venue venue = getVenueOrThrow(id);

        venue.setName(request.name().trim());
        venue.setCity(request.city().trim());
        venue.setCountry(request.country().trim());
        venue.setCapacity(request.capacity());

        return venueMapper.toResponse(venueRepository.save(venue));
    }

    @Transactional
    public void deleteVenue(Long id) {
        Venue venue = getVenueOrThrow(id);
        try {
            venueRepository.delete(venue);
            // Force the DELETE now so a foreign-key violation is caught here.
            venueRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResourceConflictException(
                    "The venue cannot be deleted because it is used by one or more tournaments.");
        }
    }

    private Venue getVenueOrThrow(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue with id " + id + " not found."));
    }
}
