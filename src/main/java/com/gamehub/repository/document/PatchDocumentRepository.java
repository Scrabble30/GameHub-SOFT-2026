package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.PatchDocument;


public interface PatchDocumentRepository
        extends MongoRepository<PatchDocument, Long> {}

