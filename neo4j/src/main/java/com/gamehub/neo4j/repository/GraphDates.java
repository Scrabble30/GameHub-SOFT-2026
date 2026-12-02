package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import org.neo4j.driver.Value;

public final class GraphDates {
    private GraphDates() {}
    public static LocalDateTime read(Value value) {
        if (value.isNull()) return null;
        Object date = value.asObject();
        if (date instanceof ZonedDateTime z) return z.withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        if (date instanceof OffsetDateTime o) return o.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        return value.asLocalDateTime();
    }
}
