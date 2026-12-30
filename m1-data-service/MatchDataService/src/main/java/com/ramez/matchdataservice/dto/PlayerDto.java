package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.Player;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.Player}
 */
public record PlayerDto(String playerName, String playerNickname, String playerCountry) implements Serializable {
    public PlayerDto(Player player) {
        this(player.getPlayerName(), player.getPlayerNickname(), player.getPlayerCountry());
    }
}