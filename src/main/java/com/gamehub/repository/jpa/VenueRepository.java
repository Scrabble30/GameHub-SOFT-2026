package com.gamehub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.Venue;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}
