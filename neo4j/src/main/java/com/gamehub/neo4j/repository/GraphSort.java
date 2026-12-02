package com.gamehub.neo4j.repository;

import com.gamehub.neo4j.controller.*;
import com.gamehub.neo4j.service.*;
import com.gamehub.neo4j.repository.*;

import com.gamehub.exception.BusinessValidationException;
import java.util.Map;
import org.springframework.data.domain.Sort;

public final class GraphSort {
    private GraphSort() {}
    public static String orderBy(Sort sort, Map<String, String> fields) {
        StringBuilder order = new StringBuilder();
        for (Sort.Order item : sort) {
            String field = fields.get(item.getProperty());
            if (field == null) throw new BusinessValidationException("Unsupported sort field: " + item.getProperty());
            if (!order.isEmpty()) order.append(", ");
            order.append(field).append(item.isAscending() ? " ASC" : " DESC");
        }
        return order.isEmpty() ? "id ASC" : order.toString();
    }
}
