package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.VenueDocument;

public interface VenueDocumentRepository
        extends MongoRepository<VenueDocument, Long> {}
