package com.gamehub.specification;

import org.springframework.data.jpa.domain.Specification;

import com.gamehub.entity.jpa.Team;

public class TeamSpecification {

    public static Specification<Team> nameContains(String name) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                );
    }

    public static Specification<Team> shortNameContains(String shortName) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("shortName")),
                        "%" + shortName.toLowerCase() + "%"
                );
    }
}
