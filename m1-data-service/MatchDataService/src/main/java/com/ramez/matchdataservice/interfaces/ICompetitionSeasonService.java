package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.Competition;
import com.ramez.matchdataservice.model.CompetitionSeason;
import com.ramez.matchdataservice.model.CompetitionSeasonId;
import com.ramez.matchdataservice.model.Season;

import java.time.LocalDateTime;

public interface ICompetitionSeasonService {

    CompetitionSeason getByID(CompetitionSeasonId competitionSeasonID);

    CompetitionSeason save(Competition competition,
                           Season season,
                           LocalDateTime matchUpdated,
                           LocalDateTime matchAvailable);
}
