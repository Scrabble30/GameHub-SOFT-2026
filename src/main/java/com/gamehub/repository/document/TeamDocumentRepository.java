package com.gamehub.repository.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.TeamDocument;

public interface TeamDocumentRepository
        extends MongoRepository<TeamDocument, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Page<TeamDocument> findByNameContainingIgnoreCase(
            String name, Pageable pageable);

    Page<TeamDocument> findByShortNameContainingIgnoreCase(
            String shortName, Pageable pageable);

    Page<TeamDocument> findByNameContainingIgnoreCaseAndShortNameContainingIgnoreCase(
            String name, String shortName, Pageable pageable);
}