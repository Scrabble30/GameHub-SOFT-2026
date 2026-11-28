package com.gamehub.specification;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

import com.gamehub.entity.jpa.Tournament;

public class TournamentSpecification {

    public static Specification<Tournament> nameContains(String name) {
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("name")),
                "%" + name.toLowerCase() + "%");
    }

    public static Specification<Tournament> startDateGte(LocalDateTime date) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startDate"), date);
    }

    public static Specification<Tournament> startDateLte(LocalDateTime date) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("startDate"), date);
    }

    public static Specification<Tournament> endDateGte(LocalDateTime date) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("endDate"), date);
    }

    public static Specification<Tournament> endDateLte(LocalDateTime date) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("endDate"), date);
    }
}
