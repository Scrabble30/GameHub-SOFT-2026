package com.gamehub.repository.document;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.gamehub.entity.document.PlayerDocument;

public interface PlayerDocumentRepository
        extends MongoRepository<PlayerDocument, Long> {

    boolean existsByNicknameIgnoreCase(String nickname);

    boolean existsByNicknameIgnoreCaseAndIdNot(
            String nickname,
            Long id
    );

    Optional<PlayerDocument> findByNicknameIgnoreCase(String nickname);

    Page<PlayerDocument> findByNicknameContainingIgnoreCase(
            String nickname,
            Pageable pageable
    );

    Optional<PlayerDocument> findFirstByOrderByIdDesc();
}