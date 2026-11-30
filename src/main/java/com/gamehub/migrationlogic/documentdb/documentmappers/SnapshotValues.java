package com.gamehub.migrationlogic.documentdb.documentmappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Provides helpers for reading values from MySQL snapshot rows.
 * Converts fields such as IDs, dates, numbers, and text.
 * The MongoDB document mappers use these helpers.
 */
final class SnapshotValues {
    private SnapshotValues() { }
    static Long id(Map<String, Object> row, String key) {
        Number value = (Number) row.get(key);
        return value == null ? null : value.longValue();
    }
    static Integer integer(Map<String, Object> row, String key) {
        Number value = (Number) row.get(key);
        return value == null ? null : value.intValue();
    }
    static LocalDateTime time(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value instanceof OffsetDateTime offset ? offset.toLocalDateTime() : (LocalDateTime) value;
    }
    static LocalDate date(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value instanceof LocalDateTime dateTime ? dateTime.toLocalDate() : (LocalDate) value;
    }
    static String string(Map<String, Object> row, String key) {
        return (String) row.get(key);
    }
}
