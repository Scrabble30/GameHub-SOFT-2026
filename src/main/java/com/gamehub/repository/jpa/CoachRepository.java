package com.gamehub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.Coach;

public interface CoachRepository extends JpaRepository<Coach, Long> {
}
