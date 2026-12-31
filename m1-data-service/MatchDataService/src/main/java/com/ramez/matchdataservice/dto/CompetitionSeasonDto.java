package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.CompetitionSeason;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.CompetitionSeason}
 */
public record CompetitionSeasonDto(CompetitionDto competition, SeasonDto season) implements Serializable {
    public CompetitionSeasonDto(CompetitionSeasonDto cs) {
        this(new CompetitionDto(cs.competition.competitionName(),
                        cs.competition().competitionGender(),
                        cs.competition().countryName()),
                new SeasonDto(cs.season().seasonName()));
    }

    public CompetitionSeasonDto(CompetitionSeason cs) {
        this(  new CompetitionDto(cs.getCompetition()) ,
                new SeasonDto(cs.getSeason())
        );
    }
}