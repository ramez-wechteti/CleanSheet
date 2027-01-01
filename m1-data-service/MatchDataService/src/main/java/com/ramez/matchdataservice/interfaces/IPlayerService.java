package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.dto.PlayerDto;
import com.ramez.matchdataservice.model.Player;

import java.util.List;

public interface IPlayerService {

    Player findByStatsbombId(Long statsbombId);
    Player save(Player player);
    List<PlayerDto> searchPlayers(String search);
}
