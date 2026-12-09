package com.gamehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    boolean existsByExternalItemId(Integer externalItemId);
}
