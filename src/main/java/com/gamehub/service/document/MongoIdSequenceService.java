package com.gamehub.service.document;

import com.gamehub.entity.document.MongoSequenceDocument;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MongoIdSequenceService {

    private final MongoTemplate mongoTemplate;

    public long nextId(String sequenceName, long currentMaximumId) {

        Query query = Query.query(
                Criteria.where("_id").is(sequenceName)
        );

        // Create the counter the first time it is needed.
        try {
            mongoTemplate.upsert(
                    query,
                    new Update().setOnInsert("value", currentMaximumId),
                    MongoSequenceDocument.class
            );
        } catch (DuplicateKeyException ignored) {
            // Another request created the counter concurrently.
        }

        // Make sure the counter is not below the highest migrated ID.
        mongoTemplate.updateFirst(
                query,
                new Update().max("value", currentMaximumId),
                MongoSequenceDocument.class
        );

        // Atomically increment and return the new value.
        MongoSequenceDocument updated = mongoTemplate.findAndModify(
                query,
                new Update().inc("value", 1),
                FindAndModifyOptions.options().returnNew(true),
                MongoSequenceDocument.class
        );

        if (updated == null) {
            throw new IllegalStateException(
                    "Could not allocate MongoDB ID for sequence '"
                            + sequenceName + "'."
            );
        }

        return updated.getValue();
    }
}