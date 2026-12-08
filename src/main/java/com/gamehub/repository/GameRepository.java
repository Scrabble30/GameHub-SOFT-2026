package com.gamehub.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gamehub.entity.Game;

public interface GameRepository extends JpaRepository<Game, Long> {

    Optional<Game> findByMatch_IdAndGameNumber(
            Long matchId,
            Integer gameNumber);
}
