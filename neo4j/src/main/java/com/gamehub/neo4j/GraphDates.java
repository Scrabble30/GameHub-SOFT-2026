package com.gamehub.neo4j;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import org.neo4j.driver.Value;

final class GraphDates {
    private GraphDates() {}
    static LocalDateTime read(Value value) {
        if (value.isNull()) return null;
        Object date = value.asObject();
        if (date instanceof ZonedDateTime z) return z.withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        if (date instanceof OffsetDateTime o) return o.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        return value.asLocalDateTime();
    }
}
