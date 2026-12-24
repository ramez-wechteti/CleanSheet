package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.Team;

public interface ITeamService {
    Team findByStatsBombId(Long statsbombId);

    Team save(Team team);
}
