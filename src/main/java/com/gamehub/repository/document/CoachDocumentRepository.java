package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.CoachDocument;


public interface CoachDocumentRepository
        extends MongoRepository<CoachDocument, Long> {}
