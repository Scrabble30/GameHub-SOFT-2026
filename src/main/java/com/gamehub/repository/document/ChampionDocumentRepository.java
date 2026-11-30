package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.ChampionDocument;

/**
 * Provides MongoDB access for champion documents.
 * Spring Data supplies operations such as saving documents.
 * The migration service uses it to save the mapped data.
 */
public interface ChampionDocumentRepository
        extends MongoRepository<ChampionDocument, Long> {
}
