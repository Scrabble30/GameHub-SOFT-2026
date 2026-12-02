package com.gamehub.repository.document;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.PlayerAiAnalysisDocument;

public interface PlayerAiAnalysisDocumentRepository
        extends MongoRepository<PlayerAiAnalysisDocument, String> {

                boolean existsByPlayerId(Long playerId);
}