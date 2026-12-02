package com.gamehub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.jpa.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    boolean existsByExternalItemId(Integer externalItemId);
}
