package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.ItemDocument;


public interface ItemDocumentRepository
        extends MongoRepository<ItemDocument, Long> {}