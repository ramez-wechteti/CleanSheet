package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.Season;

public interface ISeasonService {

    Season findByStatsbombId(Long statsbombId);

    Season save(Season season);
}
