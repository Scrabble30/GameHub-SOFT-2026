package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.TournamentDocument;

/**
 * Provides MongoDB access for tournament documents.
 * Spring Data supplies operations such as saving documents.
 * The migration service uses it to save the mapped data.
 */
public interface TournamentDocumentRepository
        extends MongoRepository<TournamentDocument, Long> {
}
