package com.gamehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.Coach;

public interface CoachRepository extends JpaRepository<Coach, Long> {
}
