package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.Player;

public interface IPlayerService {

    Player findByStatsbombId(Long statsbombId);
    Player save(Player player);
}
