package com.gamehub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.Patch;

public interface PatchRepository extends JpaRepository<Patch, Long> {

    boolean existsByVersion(String version);
}
