package com.gamehub.entity.jpa;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "player_game_items")
public class PlayerGameItem {

    @EmbeddedId
    private PlayerGameItemId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(
            name = "game_id",
            referencedColumnName = "game_id",
            insertable = false,
            updatable = false
        ),
        @JoinColumn(
            name = "player_id",
            referencedColumnName = "player_id",
            insertable = false,
            updatable = false
        )
    })
    private PlayerGameStats playerGameStats;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    public PlayerGameItem(
            PlayerGameStats playerGameStats,
            Byte itemSlot,
            Item item
    ) {
        this.playerGameStats = playerGameStats;
        this.item = item;

        this.id = new PlayerGameItemId(
                playerGameStats.getId().getGameId(),
                playerGameStats.getId().getPlayerId(),
                itemSlot
        );
    }
}