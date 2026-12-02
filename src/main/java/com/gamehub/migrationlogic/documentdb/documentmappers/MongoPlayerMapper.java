package com.gamehub.migrationlogic.documentdb.documentmappers;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.gamehub.dto.PlayerRequest;
import com.gamehub.dto.PlayerResponse;
import com.gamehub.entity.document.PlayerDocument;

@Component
public class MongoPlayerMapper {

    public PlayerDocument toNewDocument(PlayerRequest request) {

        PlayerDocument player = new PlayerDocument();

        player.setNickname(request.nickname().trim());
        player.setTeamHistory(new ArrayList<>());

        return player;
    }

    public PlayerResponse toResponse(PlayerDocument player) {

        return new PlayerResponse(
                player.getId(),
                player.getNickname()
        );
    }
}