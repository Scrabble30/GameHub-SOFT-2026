package com.gamehub.entity.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "mongo_sequences")
public class MongoSequenceDocument {

    @Id
    private String id;

    private long value;

    public MongoSequenceDocument() {
    }

    public MongoSequenceDocument(String id, long value) {
        this.id = id;
        this.value = value;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }
}