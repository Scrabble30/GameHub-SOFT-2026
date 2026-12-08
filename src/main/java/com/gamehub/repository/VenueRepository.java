package com.gamehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.Venue;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}
