package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.MatchDocument;

/**
 * Provides MongoDB access for match documents.
 * Spring Data supplies operations such as saving documents.
 * The migration service uses it to save the mapped data.
 */
public interface MatchDocumentRepository
        extends MongoRepository<MatchDocument, Long> {
}
