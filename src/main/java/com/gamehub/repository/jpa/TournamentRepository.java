package com.gamehub.repository.jpa;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.gamehub.entity.jpa.Tournament;

public interface TournamentRepository extends JpaRepository<Tournament, Long>, JpaSpecificationExecutor<Tournament> {

    @Override
    @EntityGraph(attributePaths = "venue")
    Optional<Tournament> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "venue")
    Page<Tournament> findAll(Specification<Tournament> spec, Pageable pageable);

    Optional<Tournament> findByName(String name);

    boolean existsByName(String name);
}
