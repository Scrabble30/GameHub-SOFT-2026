package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.TeamDocument;

/**
 * Provides MongoDB access for team documents.
 * Spring Data supplies operations such as saving documents.
 * The migration service uses it to save the mapped data.
 */
public interface TeamDocumentRepository
        extends MongoRepository<TeamDocument, Long> {
}
