package com.gamehub.repository.document;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.gamehub.entity.document.PlayerDocument;
import com.gamehub.testconfig.MongoTestConfiguration;

@DataMongoTest
@Import(MongoTestConfiguration.class)
class MongoPlayerDocumentRepositoryIntegrationTests {

    @Autowired
    private PlayerDocumentRepository playerRepository;

    @BeforeEach
    void cleanDatabase() {
        playerRepository.deleteAll();
    }

    @Test
    void findsNicknameFragmentsIgnoringCaseAndAppliesPagination() {
        playerRepository.saveAll(List.of(
                player(101L, "ShadowFalcon"),
                player(102L, "ShadowWolf"),
                player(103L, "BrightFalcon")
        ));

        PageRequest firstPage = PageRequest.of(
                0,
                1,
                Sort.by(Sort.Direction.ASC, "nickname")
        );

        Page<PlayerDocument> firstResult = playerRepository
                .findByNicknameContainingIgnoreCase("sHaDoW", firstPage);
        Page<PlayerDocument> secondResult = playerRepository
                .findByNicknameContainingIgnoreCase("sHaDoW", firstPage.next());

        assertEquals(2, firstResult.getTotalElements());
        assertEquals(2, firstResult.getTotalPages());
        assertEquals("ShadowFalcon", firstResult.getContent().get(0).getNickname());
        assertEquals("ShadowWolf", secondResult.getContent().get(0).getNickname());
    }

    private static PlayerDocument player(Long id, String nickname) {
        PlayerDocument player = new PlayerDocument();
        player.setId(id);
        player.setNickname(nickname);
        return player;
    }
}
