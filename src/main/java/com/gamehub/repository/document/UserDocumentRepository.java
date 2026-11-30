package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.UserDocument;

/**
 * Provides MongoDB access for user documents.
 * Spring Data supplies operations such as saving documents.
 * The migration service uses it to save the mapped data.
 */
public interface UserDocumentRepository
        extends MongoRepository<UserDocument, Long> {
}
