package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.Competition;

public interface ICompetitionService {

    Competition findByStatsbombId(Long statsbombId);

    Competition save(Competition competition);
}
