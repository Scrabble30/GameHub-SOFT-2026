package com.gamehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.Patch;

public interface PatchRepository extends JpaRepository<Patch, Long> {

    boolean existsByVersion(String version);
}
