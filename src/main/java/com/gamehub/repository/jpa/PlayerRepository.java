package com.gamehub.repository.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.gamehub.entity.jpa.Player;

public interface PlayerRepository extends JpaRepository<Player, Long>, JpaSpecificationExecutor<Player> {
    boolean existsByNickname(String nickname);

    Optional<Player> findByNicknameIgnoreCase(String nickname);
}