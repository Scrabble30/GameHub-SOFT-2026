package com.gamehub.repository.document;

import com.gamehub.entity.document.PlayerDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Provides MongoDB access for player documents.
 * Spring Data supplies operations such as saving documents.
 * The migration service uses it to save the mapped data.
 */
public interface PlayerDocumentRepository
        extends MongoRepository<PlayerDocument, Long> {
}